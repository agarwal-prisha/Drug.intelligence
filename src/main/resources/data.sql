-- Sample drug data for testing
INSERT INTO drug_info (name, generic_name, brand_name, description, dosage_form, strength, manufacturer, created_at, updated_at)
VALUES 
('Acetaminophen', 'acetaminophen', 'Tylenol', 'Pain reliever and fever reducer', 'Tablet', '500mg', 'Johnson & Johnson', NOW(), NOW()),
('Ibuprofen', 'ibuprofen', 'Advil', 'Nonsteroidal anti-inflammatory drug', 'Tablet', '200mg', 'Pfizer', NOW(), NOW()),
('Aspirin', 'aspirin', 'Bayer', 'Pain reliever and blood thinner', 'Tablet', '325mg', 'Bayer', NOW(), NOW());

-- Sample indications
INSERT INTO drug_indications (drug_id, indications)
VALUES 
(1, 'Pain relief'),
(1, 'Fever reduction'),
(2, 'Pain relief'),
(2, 'Inflammation reduction'),
(3, 'Pain relief'),
(3, 'Cardiovascular protection');

-- Sample side effects
INSERT INTO drug_side_effects (drug_id, side_effects)
VALUES 
(1, 'Liver damage (with overdose)'),
(2, 'Stomach irritation'),
(2, 'Increased bleeding risk'),
(3, 'Stomach bleeding'),
(3, 'Increased bleeding risk');