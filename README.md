# Electricity Bill Calculator GUI (Java Swing)

## Project Overview
A desktop Electricity Bill Calculator built with Java Swing. It demonstrates GUI programming concepts including AWT, Swing components, event handling, and layout managers. The bill is computed using a slab-based tariff.

## Features
- Enter consumer name, consumer number and connection category (Domestic / Commercial / Industrial).
- Enter previous and current meter readings; units consumed are calculated automatically.
- Slab-wise energy charge calculation with a full bill breakdown.
- Adds fixed charges and 5% electricity duty to produce the total payable amount.
- Validates empty, non-numeric, negative and zero-consumption inputs, and current reading less than previous reading.
- Billing history table for the current session.
- Success and error messages using `JOptionPane`.
- Calculate, Clear and Exit buttons.

## Tariff Used (illustrative values only)
| Category   | Slabs (units : ₹/unit)                                   | Fixed Charge |
|------------|----------------------------------------------------------|--------------|
| Domestic   | 1–100: 3.50, 101–200: 5.00, 201–300: 7.00, above 300: 9.00 | ₹50  |
| Commercial | 1–100: 6.50, 101–300: 8.00, above 300: 10.00             | ₹150 |
| Industrial | 1–500: 7.00, above 500: 9.00                             | ₹400 |

`Total = Energy Charges + Fixed Charge + (5% × Energy Charges)`

Example: Domestic, 375 units → Energy ₹2225.00 + Fixed ₹50.00 + Duty ₹111.25 = **₹2386.25**

## Concepts Used
- **AWT:** `Color`, `Font`, `Dimension`, `Insets`, `GridLayout`, `BorderLayout`, `GridBagLayout`.
- **Swing:** `JFrame`, `JPanel`, `JLabel`, `JTextField`, `JTextArea`, `JComboBox`, `JButton`, `JTable`, `JScrollPane`, `JOptionPane`.
- **Event Handling:** `ActionListener` via `addActionListener(...)` on the Calculate, Clear and Exit buttons.
- **Layout Managers:** `BorderLayout`, `GridLayout`, `GridBagLayout`, `BoxLayout`.
- **Table Model:** `DefaultTableModel` for billing history.

## Requirements
- JDK 8 or later
- Any Java IDE (IntelliJ IDEA, Eclipse, NetBeans, VS Code) or a terminal

## Project Structure
```text
ElectricityBillCalculatorGUI/
├── ElectricityBillCalculatorGUI.java
├── Output_Screenshot.png
└── README.md
```

## How to Run

### Using Terminal / Command Prompt
1. Extract the ZIP file.
2. Open a terminal in the extracted `ElectricityBillCalculatorGUI` folder.
3. Compile: `javac ElectricityBillCalculatorGUI.java`
4. Run: `java ElectricityBillCalculatorGUI`

### Using an IDE
1. Create or open a Java project.
2. Add `ElectricityBillCalculatorGUI.java` to the source folder.
3. Run the `main()` method.

## How to Use
1. Launch the application.
2. Enter the consumer name and consumer number.
3. Select the connection category.
4. Enter the previous and current meter readings.
5. Click **Calculate Bill**.
6. View the breakdown, the latest bill amount and the billing history. Use **Clear** to start a new bill.

## Important Note
Educational demonstration only. Tariff rates are illustrative and do not match any real electricity board. No database is used and records are not saved after the program closes.
