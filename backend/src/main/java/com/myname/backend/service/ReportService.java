package com.myname.backend.service;

import com.myname.backend.dto.ReportResponse;
import com.myname.backend.model.Department;
import com.myname.backend.model.Product;
import com.myname.backend.model.Role;
import com.myname.backend.model.StockMovement;
import com.myname.backend.model.User;
import com.myname.backend.repository.DepartmentRepository;
import com.myname.backend.repository.ProductRepository;
import com.myname.backend.repository.StockMovementRepository;
import com.myname.backend.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Builds the numbers behind the report charts from recorded stock movements.
 *   daily   -> last 14 days
 *   weekly  -> last 12 weeks (weeks start on Monday)
 *   monthly -> last 12 months
 *   yearly  -> last 5 years
 */
@Service
public class ReportService {

    private enum ReportPeriod { DAILY, WEEKLY, MONTHLY, YEARLY }

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);

    private final StockMovementRepository movementRepository;
    private final ProductRepository productRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public ReportService(StockMovementRepository movementRepository,
                         ProductRepository productRepository,
                         DepartmentRepository departmentRepository,
                         UserRepository userRepository) {
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    private static class ProductTotals {
        final String sku;
        final String name;
        long in;
        long out;

        ProductTotals(String sku, String name) {
            this.sku = sku;
            this.name = name;
        }
    }

    private static class StaffTotals {
        final String name;
        long adjustments;
        long in;
        long out;

        StaffTotals(String name) {
            this.name = name;
        }
    }

    @Transactional(readOnly = true)
    public ReportResponse stockReport(String username, String periodName, Long requestedDepartmentId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        // Work out which department the report covers. HODs are locked to their own.
        Long departmentId;
        String scope;
        if (user.getRole() == Role.ADMIN) {
            if (requestedDepartmentId == null) {
                departmentId = null;
                scope = "All departments";
            } else {
                Department d = departmentRepository.findById(requestedDepartmentId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Department not found"));
                departmentId = d.getId();
                scope = d.getName();
            }
        } else if (user.getRole() == Role.HOD && user.getDepartment() != null) {
            departmentId = user.getDepartment().getId();
            scope = user.getDepartment().getName();
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Reports are only available to admins and heads of department");
        }

        ReportPeriod period = parsePeriod(periodName);
        LocalDate today = LocalDate.now();
        List<LocalDate> starts = bucketStarts(period, today);
        LocalDate first = starts.get(0);

        List<StockMovement> movements = departmentId == null
                ? movementRepository.findSince(first.atStartOfDay())
                : movementRepository.findByDepartmentSince(first.atStartOfDay(), departmentId);

        Map<LocalDate, long[]> buckets = new LinkedHashMap<>();
        for (LocalDate start : starts) {
            buckets.put(start, new long[2]);   // [stock in, stock out]
        }
        Map<Long, ProductTotals> byProduct = new HashMap<>();
        Map<Long, StaffTotals> byStaff = new HashMap<>();
        long totalIn = 0;
        long totalOut = 0;
        long adjustments = 0;

        for (StockMovement m : movements) {
            long[] bucket = buckets.get(bucketStart(period, m.getCreatedAt().toLocalDate()));
            if (bucket == null) {
                continue;   // outside the window
            }
            long in = Math.max(m.getChangeAmount(), 0);
            long out = Math.max(-m.getChangeAmount(), 0);
            bucket[0] += in;
            bucket[1] += out;
            totalIn += in;
            totalOut += out;
            adjustments++;

            Product p = m.getProduct();
            ProductTotals pt = byProduct.computeIfAbsent(p.getId(), k -> new ProductTotals(p.getSku(), p.getName()));
            pt.in += in;
            pt.out += out;

            User actor = m.getUser();
            long actorKey = actor == null ? -1L : actor.getId();
            StaffTotals st = byStaff.computeIfAbsent(actorKey,
                    k -> new StaffTotals(actor == null ? "Removed user" : actor.getFullName()));
            st.adjustments++;
            st.in += in;
            st.out += out;
        }

        List<ReportResponse.Bucket> bucketList = new ArrayList<>();
        for (Map.Entry<LocalDate, long[]> e : buckets.entrySet()) {
            bucketList.add(new ReportResponse.Bucket(label(period, e.getKey()), e.getValue()[0], e.getValue()[1]));
        }

        List<ReportResponse.ProductActivity> topProducts = byProduct.values().stream()
                .sorted(Comparator.comparingLong((ProductTotals t) -> t.in + t.out).reversed())
                .limit(5)
                .map(t -> new ReportResponse.ProductActivity(t.sku, t.name, t.in, t.out))
                .toList();

        List<ReportResponse.StaffActivity> staff = byStaff.values().stream()
                .sorted(Comparator.comparingLong((StaffTotals t) -> t.adjustments).reversed())
                .map(t -> new ReportResponse.StaffActivity(t.name, t.adjustments, t.in, t.out))
                .toList();

        // Current stock position (not tied to the period)
        List<Product> scopeProducts = departmentId == null
                ? productRepository.findAll(Sort.by("name"))
                : productRepository.findByDepartmentId(departmentId, Sort.by("name"));
        List<Product> lowProducts = scopeProducts.stream()
                .filter(p -> p.getQuantity() <= p.getReorderLevel())
                .sorted(Comparator.comparingInt(Product::getQuantity))
                .toList();
        long outOfStock = lowProducts.stream().filter(p -> p.getQuantity() == 0).count();
        List<ReportResponse.LowStockItem> lowStock = lowProducts.stream()
                .limit(10)
                .map(p -> new ReportResponse.LowStockItem(p.getSku(), p.getName(), p.getQuantity(), p.getReorderLevel()))
                .toList();

        ReportResponse.Summary summary = new ReportResponse.Summary(
                totalIn, totalOut, totalIn - totalOut, adjustments,
                scopeProducts.size(), lowProducts.size(), outOfStock);

        return new ReportResponse(
                period.name().toLowerCase(), scope, first.toString(), today.toString(),
                summary, bucketList, topProducts, staff, lowStock);
    }

    // ---- period helpers ----

    private ReportPeriod parsePeriod(String name) {
        try {
            return ReportPeriod.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Period must be daily, weekly, monthly or yearly");
        }
    }

    private List<LocalDate> bucketStarts(ReportPeriod period, LocalDate today) {
        List<LocalDate> starts = new ArrayList<>();
        switch (period) {
            case DAILY -> {
                for (int i = 13; i >= 0; i--) {
                    starts.add(today.minusDays(i));
                }
            }
            case WEEKLY -> {
                LocalDate thisWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                for (int i = 11; i >= 0; i--) {
                    starts.add(thisWeek.minusWeeks(i));
                }
            }
            case MONTHLY -> {
                LocalDate thisMonth = today.withDayOfMonth(1);
                for (int i = 11; i >= 0; i--) {
                    starts.add(thisMonth.minusMonths(i));
                }
            }
            case YEARLY -> {
                LocalDate thisYear = today.withDayOfYear(1);
                for (int i = 4; i >= 0; i--) {
                    starts.add(thisYear.minusYears(i));
                }
            }
        }
        return starts;
    }

    private LocalDate bucketStart(ReportPeriod period, LocalDate date) {
        return switch (period) {
            case DAILY -> date;
            case WEEKLY -> date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            case MONTHLY -> date.withDayOfMonth(1);
            case YEARLY -> date.withDayOfYear(1);
        };
    }

    private String label(ReportPeriod period, LocalDate start) {
        return switch (period) {
            case DAILY, WEEKLY -> DAY_FORMAT.format(start);
            case MONTHLY -> MONTH_FORMAT.format(start);
            case YEARLY -> String.valueOf(start.getYear());
        };
    }
}
