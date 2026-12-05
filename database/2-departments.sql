-- STEP 2: run this AFTER starting the new backend once
-- (Hibernate creates the departments, stock_movements and product_managers tables
--  and the department_id columns on startup).

INSERT IGNORE INTO inventory.departments (name, description) VALUES
    ('Information Technology', 'Computers, peripherals and electronics'),
    ('Administration',        'Office supplies and stationery'),
    ('Facilities',            'Furniture and fittings'),
    ('Housekeeping',          'Cleaning supplies'),
    ('Logistics',             'Packaging and shipping materials');

-- Put each sample product into the department that matches its category.
UPDATE inventory.products p
JOIN inventory.departments d
  ON d.name = CASE p.category
        WHEN 'Electronics'     THEN 'Information Technology'
        WHEN 'Office Supplies' THEN 'Administration'
        WHEN 'Furniture'       THEN 'Facilities'
        WHEN 'Cleaning'        THEN 'Housekeeping'
        WHEN 'Packaging'       THEN 'Logistics'
      END
SET p.department_id = d.id;
