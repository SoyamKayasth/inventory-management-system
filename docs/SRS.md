# SOFTWARE REQUIREMENTS SPECIFICATION (SRS)

## Inventory and Production Management System (IPMS)

| Document Information | Details |
|---|---|
| Project Name | Inventory and Production Management System |
| Project Acronym | IPMS |
| Document Version | 1.0 |
| Project Type | Full-Stack Web Application |
| Application Architecture | Layered Monolithic Architecture |
| Backend | Java, Spring Boot |
| Frontend | Thymeleaf, Bootstrap, JavaScript |
| Database | PostgreSQL |
| Development IDE | Eclipse IDE |
| Target Users | Business Owner and Employees |
| Document Status | Initial Development Baseline |

# 1. Introduction

## 1.1 Purpose

The purpose of the Inventory and Production Management System is to develop a centralized web application that helps a business owner manage product manufacturing, available inventory, sales, expenses and business performance.

The system will replace manual record-keeping and automatically update inventory whenever products are manufactured, sold, returned or damaged.

It will provide accurate information about how many products have been manufactured, how many are currently being manufactured, how many are available for sale and how many have been sold.

## 1.2 Problem Statement

Small businesses often maintain production, inventory and sales records manually using notebooks, spreadsheets or separate applications.

This creates several challenges:

- Difficulty tracking manufactured products.
- Lack of information about ongoing production.
- Incorrect inventory calculations.
- Difficulty identifying available and out-of-stock products.
- Poor tracking of damaged and returned products.
- Difficulty calculating business revenue and expenses.
- Time-consuming preparation of business reports.
- Possibility of data loss and human error.

A centralized inventory management system is required to overcome these problems and simplify daily business operations.

## 1.3 Project Objectives

- Digitize product manufacturing and inventory records.
- Track ongoing and completed production.
- Automatically manage available stock.
- Maintain sales transaction history.
- Prevent overselling and negative inventory.
- Identify low-stock and out-of-stock products.
- Manage product returns and damaged products.
- Monitor business revenue and expenses.
- Generate daily, weekly, monthly and yearly reports.
- Provide secure access to business information.
- Reduce manual work and human errors.

## 1.4 Project Scope

The application will manage the following business operations.

| Module | Description |
|---|---|
| Authentication | Secure login and role-based access |
| Dashboard | Business and inventory overview |
| Category Management | Organize products into categories |
| Product Management | Manage product information |
| Production Management | Track manufacturing activities |
| Inventory Management | Manage available stock |
| Sales Management | Record and manage product sales |
| Customer Management | Maintain customer information |
| Return Management | Manage returned products |
| Damage Management | Track damaged or defective stock |
| Expense Management | Record business expenses |
| Reports and Analytics | Generate business performance reports |
| Notifications | Low-stock and out-of-stock alerts |
| Audit Management | Maintain important activity history |

## 1.5 Definitions and Abbreviations

| Term | Definition |
|---|---|
| SRS | Software Requirements Specification |
| IPMS | Inventory and Production Management System |
| SKU | Stock Keeping Unit |
| WIP | Work in Progress |
| ORM | Object Relational Mapping |
| RBAC | Role-Based Access Control |
| API | Application Programming Interface |
| Production Batch | A group of products manufactured together |
| Stock Movement | A transaction that increases or decreases inventory |
| Available Stock | Products currently available for sale |
| Low Stock | Available stock at or below a configured minimum quantity |
| Out of Stock | Product with zero available quantity |

# 2. Overall System Description

## 2.1 Product Perspective

The proposed system is a standalone web-based business management application.

The application will use Spring Boot to handle business operations, Thymeleaf to provide the user interface and PostgreSQL to store business records.

All modules will communicate through a centralized service layer to maintain consistency between production, inventory and sales.

## 2.2 System Architecture

```text
          Desktop / Mobile Browser
                     |
                     v
       Thymeleaf + Bootstrap + JavaScript
                     |
                     v
          Spring Boot Controllers
                     |
                     v
            Business Service Layer
                     |
                     v
               Repository Layer
                     |
                     v
        Spring Data JPA / Hibernate
                     |
                     v
             PostgreSQL Database
```

### Architecture Layers

| Layer | Responsibility |
|---|---|
| Presentation Layer | Display pages, forms, tables and charts |
| Controller Layer | Handle HTTP requests and responses |
| Service Layer | Implement business logic and validation |
| Repository Layer | Perform database operations |
| Entity Layer | Represent database records |
| Security Layer | Manage authentication and authorization |
| Database Layer | Store persistent business information |

## 2.3 User Classes

### Administrator / Business Owner

The administrator will have complete control over the application.

Responsibilities include managing products, employees, production, inventory, sales, expenses, reports, system settings and backups.

### Employee / Staff

Employees will have limited access according to their assigned permissions.

They may record production, check stock availability, record sales and manage permitted operational activities.

## 2.4 User Access Control

| Functionality | Administrator | Employee |
|---|:---:|:---:|
| Login | Yes | Yes |
| View Dashboard | Yes | Yes – Limited |
| Add Products | Yes | No |
| Update Products | Yes | No |
| Deactivate Products | Yes | No |
| Create Production Batch | Yes | Yes |
| Update Production | Yes | Yes |
| View Inventory | Yes | Yes |
| Adjust Inventory | Yes | No |
| Record Sales | Yes | Yes |
| View Sales History | Yes | Yes |
| Approve Returns | Yes | No |
| Manage Expenses | Yes | No |
| View Financial Reports | Yes | No |
| Manage Employees | Yes | No |
| Manage System Settings | Yes | No |
| Backup Database | Yes | No |

## 2.5 Operating Environment

| Component | Technology |
|---|---|
| Operating System | Windows / Linux |
| Development IDE | Eclipse IDE |
| IDE Extension | Spring Tools |
| Programming Language | Java 21 LTS |
| Backend Framework | Spring Boot |
| Frontend Template Engine | Thymeleaf |
| UI Framework | Bootstrap 5 |
| Client-Side Technologies | HTML5, CSS3, JavaScript |
| Database | PostgreSQL |
| Database Management | pgAdmin 4 |
| ORM | Spring Data JPA, Hibernate |
| Authentication | Spring Security |
| Build Tool | Maven |
| Data Visualization | Chart.js |
| Database Migration | Flyway |
| API Testing | Postman |
| Unit Testing | JUnit, Mockito |
| Version Control | Git and GitHub |
| Application Server | Embedded Apache Tomcat |

# 3. Functional Requirements

Priority definitions:

- **Must:** Essential functionality for the initial release.
- **Should:** Important functionality that can follow the core implementation.
- **Could:** Optional enhancement.

## 3.1 Authentication and User Management

**Module ID: MOD-01**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-AUTH-01 | Users shall log in using valid credentials. | Must |
| FR-AUTH-02 | The system shall provide secure logout functionality. | Must |
| FR-AUTH-03 | Passwords shall be stored using secure password hashing. | Must |
| FR-AUTH-04 | The system shall support ADMIN and EMPLOYEE roles. | Must |
| FR-AUTH-05 | The administrator shall create employee accounts. | Should |
| FR-AUTH-06 | The administrator shall activate or deactivate accounts. | Should |
| FR-AUTH-07 | Users shall be able to change their passwords. | Must |
| FR-AUTH-08 | Unauthorized users shall be prevented from accessing restricted pages and APIs. | Must |
| FR-AUTH-09 | The system shall provide password recovery or administrator-assisted password reset. | Should |

## 3.2 Dashboard Management

**Module ID: MOD-02**

The dashboard shall provide a centralized overview of business performance.

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-DASH-01 | Display total registered products. | Must |
| FR-DASH-02 | Display total manufactured quantity. | Must |
| FR-DASH-03 | Display products currently in production. | Must |
| FR-DASH-04 | Display available stock quantity. | Must |
| FR-DASH-05 | Display total sold quantity. | Must |
| FR-DASH-06 | Display low-stock products. | Must |
| FR-DASH-07 | Display out-of-stock products. | Must |
| FR-DASH-08 | Display damaged and defective quantities. | Should |
| FR-DASH-09 | Display sales revenue and expenses. | Should |
| FR-DASH-10 | Display recent sales and production activities. | Should |
| FR-DASH-11 | Display monthly production and sales charts. | Should |
| FR-DASH-12 | Provide date-based filtering. | Should |

### Proposed Dashboard Layout

```text
+---------------------------------------------------------+
|         INVENTORY MANAGEMENT SYSTEM                     |
+-------------+-------------+-------------+---------------+
| Manufactured| In Production| Available  | Total Sold    |
|    1,000    |     175      |    265     |     720       |
+-------------+-------------+-------------+---------------+
| Low Stock   | Out of Stock | Damaged    | Total Products|
|      3      |       1      |     15     |      10       |
+-------------+-------------+-------------+---------------+
| Sales Revenue       | Total Expenses | Profit Estimate  |
| Rs. 72,000          | Rs. 45,000     | Rs. 27,000       |
+---------------------------------------------------------+
|          Monthly Production and Sales Chart             |
+---------------------------------------------------------+
| Recent Production         | Recent Sales                |
+---------------------------------------------------------+
| Low Stock Products        | Out-of-Stock Products        |
+---------------------------------------------------------+
```

All figures displayed above are illustrative.

## 3.3 Category Management

**Module ID: MOD-03**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-CAT-01 | Administrator shall create product categories. | Must |
| FR-CAT-02 | Administrator shall update category information. | Must |
| FR-CAT-03 | Users shall view available categories. | Must |
| FR-CAT-04 | Category names shall be unique. | Must |
| FR-CAT-05 | Categories containing historical product records shall not be permanently deleted. | Must |

## 3.4 Product Management

**Module ID: MOD-04**

The product management module shall maintain information about all products manufactured and sold by the business.

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-PROD-01 | Administrator shall add new products. | Must |
| FR-PROD-02 | Administrator shall update product information. | Must |
| FR-PROD-03 | Every product shall have a unique SKU. | Must |
| FR-PROD-04 | Products shall be assigned to categories. | Must |
| FR-PROD-05 | Users shall search products by name or SKU. | Must |
| FR-PROD-06 | Administrator shall configure product selling prices. | Must |
| FR-PROD-07 | Administrator shall configure minimum stock quantities. | Must |
| FR-PROD-08 | Administrator shall upload product images. | Could |
| FR-PROD-09 | Administrator shall activate or deactivate products. | Must |
| FR-PROD-10 | Products with transaction history shall not be permanently deleted. | Must |

### Product Information

| Field | Data Type | Required |
|---|---|---|
| Product ID | BIGINT | Yes |
| Product Name | VARCHAR(150) | Yes |
| SKU | VARCHAR(50) | Yes |
| Category | Foreign Key | Yes |
| Description | TEXT | No |
| Unit of Measurement | VARCHAR(30) | Yes |
| Manufacturing Cost per Unit | DECIMAL(14,2) | No |
| Selling Price | DECIMAL(14,2) | Yes |
| Minimum Stock Quantity | INTEGER | Yes |
| Product Image | VARCHAR(500) | No |
| Status | VARCHAR(20) | Yes |
| Created Date | TIMESTAMP | Yes |
| Updated Date | TIMESTAMP | Yes |

## 3.5 Production Management

**Module ID: MOD-05**

This module is responsible for tracking products that are being manufactured and products that have completed manufacturing.

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-MFG-01 | Users shall create a new production batch. | Must |
| FR-MFG-02 | Every production batch shall have a unique batch number. | Must |
| FR-MFG-03 | Users shall select a product for manufacturing. | Must |
| FR-MFG-04 | Users shall enter the planned production quantity. | Must |
| FR-MFG-05 | Users shall record the production start date. | Must |
| FR-MFG-06 | Users shall update production status. | Must |
| FR-MFG-07 | Users shall record successfully manufactured quantities. | Must |
| FR-MFG-08 | Users shall record rejected or defective quantities. | Must |
| FR-MFG-09 | The system shall automatically add successfully completed quantities to inventory. | Must |
| FR-MFG-10 | The system shall support partial production completion. | Must |
| FR-MFG-11 | The system shall maintain production history. | Must |
| FR-MFG-12 | Duplicate production completion shall be prevented. | Must |
| FR-MFG-13 | The administrator shall cancel unfinished production batches. | Should |
| FR-MFG-14 | Users shall record actual manufacturing costs. | Should |

### Production Status

| Status | Description |
|---|---|
| PLANNED | Production has been scheduled |
| IN_PROGRESS | Products are currently being manufactured |
| PARTIALLY_COMPLETED | Some products have completed manufacturing |
| COMPLETED | The production batch has been fully processed |
| CANCELLED | Remaining production has been cancelled |

### Production Workflow

```text
        Create Production Batch
                   |
                   v
                PLANNED
                   |
                   v
              IN_PROGRESS
                   |
                   v
        Record Production Output
                   |
          +--------+--------+
          |                 |
          v                 v
     Accepted Units    Rejected Units
          |                 |
          v                 v
     Add to Stock      Defect Records
          |
          v
  PARTIALLY_COMPLETED / COMPLETED
```

### Production Example

A production batch is created for 500 units.

| Parameter | Quantity |
|---|---:|
| Planned Quantity | 500 |
| Successfully Manufactured | 300 |
| Rejected Quantity | 10 |
| Remaining in Production | 190 |
| Current Status | PARTIALLY_COMPLETED |

Only the 300 successfully manufactured units shall be added to available inventory.

The remaining 190 units shall be displayed as work in progress.

## 3.6 Inventory Management

**Module ID: MOD-06**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-INV-01 | The system shall maintain available stock for every product. | Must |
| FR-INV-02 | Completed production shall automatically increase available stock. | Must |
| FR-INV-03 | Completed sales shall automatically decrease available stock. | Must |
| FR-INV-04 | Approved resellable returns shall increase stock. | Must |
| FR-INV-05 | Damaged stock shall decrease available stock. | Must |
| FR-INV-06 | Negative stock shall not be permitted. | Must |
| FR-INV-07 | The system shall identify low-stock products. | Must |
| FR-INV-08 | The system shall identify out-of-stock products. | Must |
| FR-INV-09 | Administrator shall perform manual stock adjustments with a reason. | Must |
| FR-INV-10 | All stock changes shall be recorded in stock movement history. | Must |
| FR-INV-11 | Users shall filter inventory by product, category and stock status. | Should |
| FR-INV-12 | Administrator shall record initial opening stock. | Must |

### Inventory Calculation

```text
Available Stock =
    Opening Stock
    + Successfully Completed Production
    + Resellable Customer Returns
    + Positive Stock Adjustments
    - Completed Sales
    - Damaged Stock
    - Negative Stock Adjustments
```

Rejected manufacturing units shall not be added to available inventory.

### Inventory Status

| Status | Condition |
|---|---|
| IN_STOCK | Available quantity exceeds minimum stock quantity |
| LOW_STOCK | Available quantity is greater than zero but at or below the minimum stock quantity |
| OUT_OF_STOCK | Available quantity equals zero |

### Stock Movement Types

| Movement Type | Inventory Effect |
|---|---|
| OPENING_STOCK | Increase |
| PRODUCTION_IN | Increase |
| SALE_OUT | Decrease |
| RETURN_IN | Increase |
| DAMAGE_OUT | Decrease |
| ADJUSTMENT_IN | Increase |
| ADJUSTMENT_OUT | Decrease |
| SALE_REVERSAL | Increase |

## 3.7 Sales Management

**Module ID: MOD-07**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-SALE-01 | Users shall create sales transactions. | Must |
| FR-SALE-02 | Every sale shall have a unique invoice number. | Must |
| FR-SALE-03 | A sale shall support multiple products. | Must |
| FR-SALE-04 | The system shall validate available stock before confirming a sale. | Must |
| FR-SALE-05 | The system shall calculate product subtotals. | Must |
| FR-SALE-06 | The system shall calculate the total sales amount. | Must |
| FR-SALE-07 | Users shall apply permitted discounts. | Should |
| FR-SALE-08 | The system shall decrease available stock after sale confirmation. | Must |
| FR-SALE-09 | The system shall record payment methods. | Should |
| FR-SALE-10 | Users shall view sales history. | Must |
| FR-SALE-11 | Users shall search sales by invoice number, customer or date. | Should |
| FR-SALE-12 | The administrator shall cancel eligible sales through reversal transactions. | Must |
| FR-SALE-13 | The system shall generate printable sales receipts. | Should |
| FR-SALE-14 | The system shall support pending and completed payments. | Should |

### Sales Workflow

```text
             Create New Sale
                    |
                    v
              Select Products
                    |
                    v
               Enter Quantity
                    |
                    v
           Check Available Stock
                    |
          +---------+---------+
          |                   |
       Sufficient         Insufficient
          |                   |
          v                   v
    Calculate Total       Show Error
          |
          v
       Confirm Sale
          |
          v
   Update Inventory Stock
          |
          v
   Save Transaction & Receipt
```

### Sales Calculation

```text
Item Subtotal = Quantity × Unit Selling Price

Total Amount = Sum of Item Subtotals

Final Amount = Total Amount - Discount + Applicable Tax
```

Tax calculation shall only be enabled when applicable tax rules have been configured.

### Sales Status

| Status | Description |
|---|---|
| DRAFT | Sale has not been confirmed |
| COMPLETED | Sale has been confirmed and stock deducted |
| PARTIALLY_RETURNED | Some sold products have been returned |
| RETURNED | All eligible sold products have been returned |
| CANCELLED | Sale has been cancelled and eligible stock movements reversed |

## 3.8 Customer Management

**Module ID: MOD-08**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-CUST-01 | Users shall register customers. | Should |
| FR-CUST-02 | Users shall update customer information. | Should |
| FR-CUST-03 | Users shall search customers. | Should |
| FR-CUST-04 | The system shall maintain customer purchase history. | Should |
| FR-CUST-05 | The system shall support walk-in customers without registration. | Must |

## 3.9 Return and Damage Management

**Module ID: MOD-09**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-RET-01 | Users shall record customer product returns. | Should |
| FR-RET-02 | Returns shall reference original sales transactions. | Must |
| FR-RET-03 | Returned quantity shall not exceed eligible sold quantity. | Must |
| FR-RET-04 | Returns shall be classified as resellable or damaged. | Must |
| FR-RET-05 | Approved resellable returns shall be added to inventory. | Must |
| FR-RET-06 | Damaged returns shall not increase available stock. | Must |
| FR-RET-07 | Users shall record damaged inventory with a reason. | Must |
| FR-RET-08 | The system shall maintain return and damage history. | Must |
| FR-RET-09 | Refund amounts shall be recorded where applicable. | Should |

## 3.10 Expense Management

**Module ID: MOD-10**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-EXP-01 | Administrator shall record business expenses. | Should |
| FR-EXP-02 | Administrator shall categorize expenses. | Should |
| FR-EXP-03 | Expenses shall include amount, date and description. | Should |
| FR-EXP-04 | Administrator shall view expense history. | Should |
| FR-EXP-05 | The system shall generate expense summaries. | Should |
| FR-EXP-06 | Expenses shall optionally be linked to production batches. | Should |

### Expense Categories

- Raw materials
- Manufacturing costs
- Employee salaries
- Packaging
- Transportation
- Electricity
- Rent
- Maintenance
- Marketing
- Other expenses

## 3.11 Reports and Analytics

**Module ID: MOD-11**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-REP-01 | Generate daily production reports. | Must |
| FR-REP-02 | Generate weekly production reports. | Must |
| FR-REP-03 | Generate monthly production reports. | Must |
| FR-REP-04 | Generate sales reports. | Must |
| FR-REP-05 | Generate current inventory reports. | Must |
| FR-REP-06 | Generate low-stock and out-of-stock reports. | Must |
| FR-REP-07 | Generate product-wise sales reports. | Must |
| FR-REP-08 | Generate expense reports. | Should |
| FR-REP-09 | Generate estimated profit reports. | Should |
| FR-REP-10 | Support custom date range filtering. | Should |
| FR-REP-11 | Export reports to Excel or CSV. | Could |
| FR-REP-12 | Export reports to PDF. | Could |
| FR-REP-13 | Display graphical reports using Chart.js. | Should |

### Example Product Report

| Product | Manufactured | In Production | Sold | Damaged Stock | Available |
|---|---:|---:|---:|---:|---:|
| Product A | 500 | 50 | 320 | 10 | 170 |
| Product B | 300 | 100 | 200 | 5 | 95 |
| Product C | 200 | 25 | 200 | 0 | 0 |
| **Total** | **1,000** | **175** | **720** | **15** | **265** |

This example assumes zero opening stock, returns and adjustments.

### Financial Calculations

```text
Net Sales Revenue = Sales Revenue - Refunds

Gross Profit = Net Sales Revenue - Cost of Goods Sold

Estimated Net Profit = Gross Profit - Operating Expenses
```

Manufacturing expenses already included in the cost of goods sold shall not be deducted twice.

Profit reports shall be treated as estimates unless complete manufacturing and accounting costs are maintained.

## 3.12 Notification Management

**Module ID: MOD-12**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-NOT-01 | Display low-stock alerts. | Must |
| FR-NOT-02 | Display out-of-stock alerts. | Must |
| FR-NOT-03 | Display pending production batches. | Should |
| FR-NOT-04 | Display pending payment alerts. | Could |
| FR-NOT-05 | Support email notifications. | Could |

## 3.13 Audit and Backup Management

**Module ID: MOD-13**

| Requirement ID | Requirement | Priority |
|---|---|---|
| FR-AUD-01 | Record important business operations. | Must |
| FR-AUD-02 | Record the user responsible for stock changes. | Must |
| FR-AUD-03 | Record transaction timestamps. | Must |
| FR-AUD-04 | Preserve historical transaction records. | Must |
| FR-AUD-05 | Support PostgreSQL database backups. | Must |
| FR-AUD-06 | Provide a documented database restoration procedure. | Must |

# 4. Non-Functional Requirements

## 4.1 Performance Requirements

| ID | Requirement |
|---|---|
| NFR-PER-01 | Normal application pages should load within 2 seconds under the defined test environment. |
| NFR-PER-02 | Standard database operations should complete within 1 second under normal load. |
| NFR-PER-03 | The system should initially support at least 10,000 product records. |
| NFR-PER-04 | The system should support at least 20 concurrent users. |
| NFR-PER-05 | Large tables shall support pagination and filtering. |

These are proposed performance targets that must be validated through testing.

## 4.2 Security Requirements

| ID | Requirement |
|---|---|
| NFR-SEC-01 | The application shall implement Spring Security. |
| NFR-SEC-02 | Passwords shall be hashed using BCrypt or an equivalent secure algorithm. |
| NFR-SEC-03 | Restricted operations shall require appropriate permissions. |
| NFR-SEC-04 | All user inputs shall be validated on the server. |
| NFR-SEC-05 | Database queries shall use safe parameter binding. |
| NFR-SEC-06 | The system shall implement CSRF protection for session-based requests. |
| NFR-SEC-07 | Database credentials shall be stored outside source code. |
| NFR-SEC-08 | Production deployment shall use HTTPS. |
| NFR-SEC-09 | Inactive sessions shall expire automatically. |
| NFR-SEC-10 | Login attempts shall be protected against excessive repeated failures. |

## 4.3 Reliability Requirements

| ID | Requirement |
|---|---|
| NFR-REL-01 | Inventory transactions shall maintain data consistency. |
| NFR-REL-02 | Production and sales operations shall use database transactions. |
| NFR-REL-03 | Failed transactions shall be rolled back. |
| NFR-REL-04 | Concurrent sales shall not create negative inventory. |
| NFR-REL-05 | Duplicate transaction submissions shall be prevented. |
| NFR-REL-06 | Database constraints shall protect critical business records. |

## 4.4 Usability Requirements

| ID | Requirement |
|---|---|
| NFR-USA-01 | The application shall provide a simple and clean interface. |
| NFR-USA-02 | The interface shall be responsive on desktop, tablet and mobile browsers. |
| NFR-USA-03 | Forms shall display meaningful validation messages. |
| NFR-USA-04 | Destructive operations shall require confirmation. |
| NFR-USA-05 | Inventory status shall use clear text labels and visual indicators. |
| NFR-USA-06 | Navigation shall remain consistent across all modules. |

## 4.5 Maintainability Requirements

| ID | Requirement |
|---|---|
| NFR-MAIN-01 | The system shall follow layered architecture. |
| NFR-MAIN-02 | Business logic shall be maintained in service classes. |
| NFR-MAIN-03 | Controllers shall not directly implement complex business logic. |
| NFR-MAIN-04 | DTOs shall be used for request and response data. |
| NFR-MAIN-05 | Flyway shall manage database schema migrations. |
| NFR-MAIN-06 | Critical business logic shall have automated tests. |
| NFR-MAIN-07 | Source code shall be maintained using Git. |
| NFR-MAIN-08 | Centralized exception handling shall be implemented. |

## 4.6 Backup and Recovery Requirements

| ID | Requirement |
|---|---|
| NFR-BCK-01 | Database backups should be performed daily. |
| NFR-BCK-02 | Backup files shall be stored securely. |
| NFR-BCK-03 | Database recovery procedures shall be documented and tested. |
| NFR-BCK-04 | An initial recovery point objective of 24 hours is proposed. |
| NFR-BCK-05 | An initial recovery time objective of 4 hours is proposed. |

# 5. System Use Cases

## 5.1 Use Case Diagram

```text
                    INVENTORY MANAGEMENT SYSTEM

Administrator                                     Employee
      |                                                |
      +---------------- Login -------------------------+
      +---------------- Dashboard ---------------------+
      +---------------- View Products -----------------+
      +---------------- Manage Production -------------+
      +---------------- View Inventory ----------------+
      +---------------- Record Sales ------------------+
      +---------------- Record Returns ----------------+
      |
      +---------------- Manage Products
      +---------------- Manage Categories
      +---------------- Manage Employees
      +---------------- Adjust Inventory
      +---------------- Manage Expenses
      +---------------- View Financial Reports
      +---------------- Approve Returns
      +---------------- Manage Settings
      +---------------- Database Backup
```

## 5.2 Use Case: Add Product

| Field | Description |
|---|---|
| Use Case ID | UC-01 |
| Actor | Administrator |
| Preconditions | Administrator is authenticated |
| Trigger | Administrator selects Add Product |
| Input | Product name, SKU, category, price and minimum stock |
| Main Flow | Enter information, validate information and save product |
| Alternative Flow | Display validation error or duplicate SKU error |
| Postcondition | Product is registered with an inventory record |

## 5.3 Use Case: Start Production

| Field | Description |
|---|---|
| Use Case ID | UC-02 |
| Actor | Administrator / Employee |
| Preconditions | Product exists and is active |
| Trigger | User creates a production batch |
| Input | Product, planned quantity and start date |
| Main Flow | Validate information, generate batch number and start production |
| Postcondition | Production batch is marked IN_PROGRESS |

## 5.4 Use Case: Record Production Completion

| Field | Description |
|---|---|
| Use Case ID | UC-03 |
| Actor | Administrator / Employee |
| Preconditions | Production batch is active |
| Input | Newly completed quantity and rejected quantity |
| Main Flow | Validate output, update production, increase inventory and record stock movement |
| Alternative Flow | Reject invalid or duplicate completion |
| Postcondition | Production and inventory records are updated atomically |

## 5.5 Use Case: Record Sale

| Field | Description |
|---|---|
| Use Case ID | UC-04 |
| Actor | Administrator / Employee |
| Preconditions | Product is active and sufficient stock is available |
| Input | Products, quantities, selling prices and payment information |
| Main Flow | Validate stock, calculate total, save sale and deduct stock |
| Alternative Flow | Reject sale when stock is insufficient |
| Postcondition | Sales history and available stock are updated |

## 5.6 Use Case: Generate Report

| Field | Description |
|---|---|
| Use Case ID | UC-05 |
| Actor | Administrator / Authorized Employee |
| Preconditions | User is authenticated |
| Input | Report type and date range |
| Main Flow | Retrieve records, calculate statistics and display report |
| Postcondition | Requested report is displayed |

# 6. Database Requirements

## 6.1 Database Configuration

| Parameter | Value |
|---|---|
| Database | PostgreSQL |
| Database Name | inventory_db |
| Default Port | 5432 |
| Database Management | pgAdmin 4 |
| Persistence Framework | Hibernate |
| Repository Framework | Spring Data JPA |
| Schema Migration | Flyway |

## 6.2 Database Tables

| No. | Table Name | Purpose |
|---:|---|---|
| 1 | users | Authentication and employee accounts |
| 2 | categories | Product categories |
| 3 | products | Product master records |
| 4 | production_batches | Production batch information |
| 5 | production_entries | Individual production completion records |
| 6 | inventory | Current product stock |
| 7 | stock_movements | Inventory transaction history |
| 8 | customers | Customer information |
| 9 | sales | Sales transaction headers |
| 10 | sale_items | Individual products sold |
| 11 | payments | Sales payment records |
| 12 | product_returns | Customer return transactions |
| 13 | return_items | Returned products |
| 14 | damage_records | Damaged inventory records |
| 15 | expenses | Business expense records |
| 16 | audit_logs | Important system activities |
| 17 | system_settings | Configurable application settings |

## 6.3 Core Database Entity Design

### Products

| Column | PostgreSQL Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key |
| sku | VARCHAR(50) | Unique, Not Null |
| name | VARCHAR(150) | Not Null |
| category_id | BIGINT | Foreign Key |
| description | TEXT | Nullable |
| unit | VARCHAR(30) | Not Null |
| manufacturing_cost | NUMERIC(14,2) | Non-negative |
| selling_price | NUMERIC(14,2) | Non-negative |
| minimum_stock | INTEGER | Non-negative |
| active | BOOLEAN | Not Null |
| created_at | TIMESTAMPTZ | Not Null |
| updated_at | TIMESTAMPTZ | Not Null |

### Production Batches

| Column | PostgreSQL Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key |
| batch_number | VARCHAR(50) | Unique |
| product_id | BIGINT | Foreign Key |
| planned_quantity | INTEGER | Greater than zero |
| completed_quantity | INTEGER | Non-negative |
| rejected_quantity | INTEGER | Non-negative |
| cancelled_quantity | INTEGER | Non-negative |
| production_status | VARCHAR(30) | Not Null |
| start_date | DATE | Nullable |
| completion_date | DATE | Nullable |
| total_cost | NUMERIC(14,2) | Non-negative |
| created_by | BIGINT | Foreign Key |
| created_at | TIMESTAMPTZ | Not Null |

### Production Entries

| Column | PostgreSQL Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key |
| batch_id | BIGINT | Foreign Key |
| request_id | UUID | Unique |
| accepted_quantity | INTEGER | Non-negative |
| rejected_quantity | INTEGER | Non-negative |
| recorded_by | BIGINT | Foreign Key |
| recorded_at | TIMESTAMPTZ | Not Null |

### Inventory

| Column | PostgreSQL Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key |
| product_id | BIGINT | Unique, Foreign Key |
| available_quantity | INTEGER | Non-negative |
| version | BIGINT | Not Null |
| last_updated | TIMESTAMPTZ | Not Null |

### Stock Movements

| Column | PostgreSQL Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key |
| product_id | BIGINT | Foreign Key |
| movement_type | VARCHAR(30) | Not Null |
| quantity | INTEGER | Greater than zero |
| stock_before | INTEGER | Non-negative |
| stock_after | INTEGER | Non-negative |
| reference_type | VARCHAR(30) | Nullable |
| reference_id | BIGINT | Nullable |
| remarks | TEXT | Nullable |
| performed_by | BIGINT | Foreign Key |
| created_at | TIMESTAMPTZ | Not Null |

### Sales

| Column | PostgreSQL Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key |
| invoice_number | VARCHAR(50) | Unique |
| request_id | UUID | Unique |
| customer_id | BIGINT | Optional Foreign Key |
| subtotal | NUMERIC(14,2) | Non-negative |
| discount | NUMERIC(14,2) | Non-negative |
| tax_amount | NUMERIC(14,2) | Non-negative |
| total_amount | NUMERIC(14,2) | Non-negative |
| sale_status | VARCHAR(30) | Not Null |
| payment_status | VARCHAR(30) | Not Null |
| sold_by | BIGINT | Foreign Key |
| sale_date | TIMESTAMPTZ | Not Null |

### Sale Items

| Column | PostgreSQL Type | Constraint |
|---|---|---|
| id | BIGINT | Primary Key |
| sale_id | BIGINT | Foreign Key |
| product_id | BIGINT | Foreign Key |
| quantity | INTEGER | Greater than zero |
| unit_price | NUMERIC(14,2) | Non-negative |
| unit_cost | NUMERIC(14,2) | Non-negative, Nullable |
| subtotal | NUMERIC(14,2) | Non-negative |

## 6.4 Entity Relationship Diagram

```text
CATEGORIES
    |
    | 1 : N
    v
PRODUCTS
    |
    +--- 1 : 1 --- INVENTORY
    |
    +--- 1 : N --- PRODUCTION_BATCHES
    |                     |
    |                     +--- 1 : N --- PRODUCTION_ENTRIES
    |
    +--- 1 : N --- STOCK_MOVEMENTS
    |
    +--- 1 : N --- DAMAGE_RECORDS
    |
    +--- 1 : N --- SALE_ITEMS
                         |
                         | N : 1
                         v
                       SALES
                         |
                         +--- N : 1 --- CUSTOMERS
                         |
                         +--- 1 : N --- PAYMENTS
                         |
                         +--- 1 : N --- PRODUCT_RETURNS
                                              |
                                              +--- 1 : N --- RETURN_ITEMS

USERS
    |
    +--- PRODUCTION_BATCHES
    +--- PRODUCTION_ENTRIES
    +--- SALES
    +--- STOCK_MOVEMENTS
    +--- AUDIT_LOGS
    +--- EXPENSES
```

# 7. Business Rules

| Rule ID | Business Rule |
|---|---|
| BR-01 | Every product shall have a unique SKU. |
| BR-02 | Every production batch shall have a unique batch number. |
| BR-03 | Every confirmed sale shall have a unique invoice number. |
| BR-04 | Planned production shall not increase available inventory. |
| BR-05 | Only successfully manufactured quantities shall increase inventory. |
| BR-06 | Rejected manufacturing quantities shall not increase inventory. |
| BR-07 | Completed, rejected and cancelled quantities shall not exceed the planned quantity. |
| BR-08 | Sales quantities shall not exceed available stock. |
| BR-09 | Available inventory shall never become negative. |
| BR-10 | All inventory changes shall have corresponding stock movement records. |
| BR-11 | Resellable returns shall increase inventory only after approval. |
| BR-12 | Damaged returns shall not increase available inventory. |
| BR-13 | Manual inventory adjustments shall require administrator permission and a reason. |
| BR-14 | Historical transactions shall not be permanently deleted. |
| BR-15 | Confirmed sales shall be corrected through returns or reversal transactions. |
| BR-16 | Production and inventory updates shall occur within the same database transaction. |
| BR-17 | Sales and inventory updates shall occur within the same database transaction. |
| BR-18 | Historical selling prices and recorded unit costs shall remain unchanged when master prices change. |
| BR-19 | The system shall prevent duplicate production and sales transactions. |
| BR-20 | Deactivated products shall not be used in new production batches or sales. |
| BR-21 | Cancelled production shall not remove previously completed stock. |
| BR-22 | Concurrent transactions shall use appropriate database locking or concurrency controls. |
| BR-23 | Monetary values shall use Java BigDecimal and PostgreSQL NUMERIC data types. |
| BR-24 | Stock status shall be calculated from actual inventory quantity. |
| BR-25 | Refunds and sale reversals shall not be counted twice in reports. |

# 8. External Interface Requirements

## 8.1 User Interface Pages

| Page | Proposed URL |
|---|---|
| Login | `/login` |
| Dashboard | `/dashboard` |
| Product List | `/products` |
| Add Product | `/products/add` |
| Edit Product | `/products/{id}/edit` |
| Categories | `/categories` |
| Production List | `/production` |
| New Production | `/production/create` |
| Production Details | `/production/{id}` |
| Inventory | `/inventory` |
| Stock Movement History | `/inventory/movements` |
| Sales List | `/sales` |
| New Sale | `/sales/create` |
| Sale Details | `/sales/{id}` |
| Customers | `/customers` |
| Returns | `/returns` |
| Damaged Products | `/damages` |
| Expenses | `/expenses` |
| Reports | `/reports` |
| Employee Management | `/users` |
| Settings | `/settings` |

## 8.2 Proposed REST API Requirements

### Product and Category APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/products` | Retrieve products |
| GET | `/api/products/{id}` | Retrieve product details |
| POST | `/api/products` | Create product |
| PUT | `/api/products/{id}` | Update product |
| PATCH | `/api/products/{id}/status` | Change product status |
| GET | `/api/categories` | Retrieve categories |
| POST | `/api/categories` | Create category |
| PUT | `/api/categories/{id}` | Update category |

### Production APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/production` | Retrieve production batches |
| GET | `/api/production/{id}` | Retrieve batch details |
| POST | `/api/production` | Create production batch |
| PATCH | `/api/production/{id}/start` | Start production |
| POST | `/api/production/{id}/entries` | Record production output |
| PATCH | `/api/production/{id}/cancel` | Cancel unfinished production |

### Inventory APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/inventory` | Retrieve inventory |
| GET | `/api/inventory/{productId}` | Retrieve product stock |
| GET | `/api/inventory/low-stock` | Retrieve low-stock products |
| GET | `/api/inventory/out-of-stock` | Retrieve out-of-stock products |
| GET | `/api/inventory/movements` | Retrieve stock history |
| POST | `/api/inventory/adjustments` | Adjust inventory |

### Sales APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/sales` | Retrieve sales history |
| GET | `/api/sales/{id}` | Retrieve sale details |
| POST | `/api/sales` | Create sale |
| POST | `/api/sales/{id}/confirm` | Confirm draft sale |
| POST | `/api/sales/{id}/cancel` | Reverse eligible sale |
| POST | `/api/sales/{id}/payments` | Record payment |
| POST | `/api/returns` | Register return |
| PATCH | `/api/returns/{id}/approve` | Approve return |

### Dashboard and Reporting APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/dashboard` | Retrieve dashboard statistics |
| GET | `/api/reports/production` | Production report |
| GET | `/api/reports/sales` | Sales report |
| GET | `/api/reports/inventory` | Inventory report |
| GET | `/api/reports/expenses` | Expense report |
| GET | `/api/reports/profit` | Estimated profit report |

# 9. Proposed Spring Boot Project Structure

```text
inventory-management-system/
|
+-- src/main/java/com/business/inventory/
|   |
|   +-- InventoryApplication.java
|   |
|   +-- config/
|   |   +-- SecurityConfig.java
|   |   +-- WebConfig.java
|   |
|   +-- controller/
|   |   +-- DashboardController.java
|   |   +-- ProductController.java
|   |   +-- CategoryController.java
|   |   +-- ProductionController.java
|   |   +-- InventoryController.java
|   |   +-- SalesController.java
|   |   +-- ReportController.java
|   |   +-- api/
|   |
|   +-- entity/
|   |   +-- User.java
|   |   +-- Category.java
|   |   +-- Product.java
|   |   +-- ProductionBatch.java
|   |   +-- ProductionEntry.java
|   |   +-- Inventory.java
|   |   +-- StockMovement.java
|   |   +-- Sale.java
|   |   +-- SaleItem.java
|   |   +-- Customer.java
|   |
|   +-- repository/
|   +-- service/
|   |   +-- impl/
|   +-- dto/
|   |   +-- request/
|   |   +-- response/
|   +-- mapper/
|   +-- enums/
|   +-- security/
|   +-- exception/
|   +-- validation/
|   +-- util/
|
+-- src/main/resources/
|   |
|   +-- static/
|   |   +-- css/
|   |   +-- js/
|   |   +-- images/
|   |
|   +-- templates/
|   |   +-- fragments/
|   |   +-- auth/
|   |   +-- dashboard/
|   |   +-- products/
|   |   +-- categories/
|   |   +-- production/
|   |   +-- inventory/
|   |   +-- sales/
|   |   +-- customers/
|   |   +-- returns/
|   |   +-- expenses/
|   |   +-- reports/
|   |   +-- users/
|   |   +-- error/
|   |
|   +-- db/migration/
|   |   +-- V1__create_initial_schema.sql
|   |   +-- V2__create_indexes.sql
|   |
|   +-- application.properties
|   +-- application-dev.properties
|   +-- application-prod.properties
|
+-- src/test/java/
+-- pom.xml
+-- README.md
+-- .gitignore
```

# 10. Testing and Acceptance Criteria

## 10.1 Testing Strategy

| Testing Type | Purpose | Tools |
|---|---|---|
| Unit Testing | Test individual business operations | JUnit, Mockito |
| Integration Testing | Test services and PostgreSQL operations | Spring Boot Test, Testcontainers |
| API Testing | Validate REST APIs | Postman |
| UI Testing | Validate application pages and forms | Manual Testing / Selenium |
| Security Testing | Validate authentication and authorization | Spring Security Test |
| Concurrency Testing | Validate simultaneous inventory operations | JUnit, Integration Tests |
| User Acceptance Testing | Validate actual business requirements | Business Owner |

## 10.2 Core Test Cases

| Test ID | Test Scenario | Expected Result |
|---|---|---|
| TC-01 | Login using valid credentials | Login successful |
| TC-02 | Login using incorrect credentials | Access denied |
| TC-03 | Create product with a unique SKU | Product created |
| TC-04 | Create duplicate SKU | Request rejected |
| TC-05 | Start production for 100 units | 100 units in production |
| TC-06 | Complete 60 units | Available stock increases by 60 |
| TC-07 | Reject 5 units during production | Available stock remains unchanged |
| TC-08 | Check remaining production | 35 units remaining |
| TC-09 | Complete remaining 35 units | Total accepted stock becomes 95 |
| TC-10 | Submit the same completion twice | Duplicate stock increase prevented |
| TC-11 | Sell 40 units | Available stock becomes 55 |
| TC-12 | Attempt to sell 60 units | Sale rejected |
| TC-13 | Approve return of 5 resellable units | Stock becomes 60 |
| TC-14 | Record 10 damaged stock units | Stock becomes 50 |
| TC-15 | Sell remaining 50 units | Product marked OUT_OF_STOCK |
| TC-16 | Employee attempts restricted admin action | Access denied |
| TC-17 | Two users attempt to sell the last unit | Only one sale succeeds |
| TC-18 | Database operation fails during sale | Complete transaction rolled back |
| TC-19 | Generate monthly sales report | Accurate sales summary displayed |
| TC-20 | Restore a valid database backup | Business records successfully recovered |

Test cases TC-05 through TC-15 form a sequential scenario with zero opening stock.

# 11. Minimum Viable Product (MVP)

The first working version shall focus on the essential operations required to manage the business.

| Module | MVP Requirement |
|---|---|
| Login | Included |
| Dashboard | Included |
| Product Management | Included |
| Category Management | Included |
| Production Management | Included |
| Partial Production Completion | Included |
| Automatic Inventory Updates | Included |
| Stock Movement History | Included |
| Sales Management | Included |
| Return and Damage Tracking | Included |
| Low-Stock Alerts | Included |
| Basic Reports | Included |
| Database Backup | Included |
| Customer Management | Subsequent Release |
| Advanced Expense Management | Subsequent Release |
| Financial Analytics | Subsequent Release |
| PDF and Excel Export | Subsequent Release |
| Email Notifications | Subsequent Release |
| Barcode and QR Scanning | Future Enhancement |

# 12. Project Development Plan

| Phase | Development Activity | Estimated Duration |
|---|---|---:|
| Phase 01 | SRS and System Design | 2 days |
| Phase 02 | PostgreSQL Database Design and Spring Boot Setup | 2 days |
| Phase 03 | Product and Category Management | 2 days |
| Phase 04 | Production Management | 3 days |
| Phase 05 | Inventory Management and Stock Movements | 3 days |
| Phase 06 | Sales, Returns and Damage Management | 3 days |
| Phase 07 | Dashboard and Reports | 3 days |
| Phase 08 | Authentication and Authorization | 2 days |
| Phase 09 | Thymeleaf Frontend Development | 4 days |
| Phase 10 | Testing, Documentation and Deployment | 3 days |
| **Total** | **Initial Application Development** | **27 working days** |

The timeline is an initial estimate for one developer. Security controls and automated tests should be introduced throughout development rather than postponed entirely until later phases.

# 13. Hardware and Software Requirements

## 13.1 Hardware Requirements

| Component | Minimum | Recommended |
|---|---|---|
| Processor | Dual Core | Intel Core i5 / Ryzen 5 or equivalent |
| RAM | 8 GB | 16 GB |
| Available Storage | 10 GB | 50 GB SSD |
| Network | Local network or localhost | Stable internet for remote deployment |

## 13.2 Software Requirements

| Software | Purpose |
|---|---|
| JDK 21 | Java application development |
| Eclipse IDE | Development environment |
| Spring Tools | Spring Boot development support |
| PostgreSQL | Database server |
| pgAdmin 4 | Database management |
| Maven | Dependency and build management |
| Postman | API testing |
| Git | Version control |
| GitHub | Source code hosting |
| Web Browser | Application access |

# 14. Risks and Mitigation

| Risk | Mitigation Strategy |
|---|---|
| Incorrect stock calculations | Centralized inventory service and automated testing |
| Duplicate production entries | Unique request identifiers and validation |
| Selling unavailable products | Stock validation and database locking |
| Data loss | Regular database backups |
| Unauthorized access | Spring Security and role-based permissions |
| Accidental deletion | Soft deletion and audit logs |
| Incorrect profit calculation | Historical unit cost records and expense classification |
| Database failure | Transaction rollback and recovery procedures |
| Simultaneous inventory updates | Concurrency controls |
| Increasing data volume | Database indexes and pagination |

# 15. Assumptions and Constraints

- The business manufactures physical products.
- Products are measured in whole units.
- The initial system manages a single business and inventory location.
- The business owner acts as the administrator.
- Employees may receive limited access.
- INR is the default business currency.
- The initial application may run locally on a business computer.
- Internet access is not required for local operation when the application and database are available on the local machine or network.
- Raw material inventory is outside the initial scope.
- E-commerce platform integrations are outside the initial scope.
- Full accounting, GST compliance and statutory invoice generation are outside the initial scope until business-specific requirements are confirmed.

# 16. Future Enhancements

- Raw material inventory management.
- Supplier management.
- Purchase order management.
- Bill of Materials (BOM).
- Automated manufacturing cost calculation.
- Barcode and QR code generation.
- Barcode-based billing.
- GST-compliant invoice generation.
- Multiple warehouses and branches.
- Customer credit and outstanding payment management.
- Automated email or WhatsApp notifications.
- Mobile application.
- Cloud deployment.
- AI-based sales forecasting.
- Demand-based production planning.
- Advanced accounting integration.

# 17. Final Project Deliverables

| Deliverable | Description |
|---|---|
| SRS Document | Complete software requirements |
| System Design | Application architecture and workflows |
| Database Design | ER diagram, schema and relationships |
| PostgreSQL Scripts | Database migration and setup scripts |
| Spring Boot Source Code | Complete backend implementation |
| Thymeleaf Frontend | Responsive application interface |
| Admin Dashboard | Centralized business analytics |
| REST APIs | Business operation endpoints |
| Postman Collection | API testing collection |
| Test Cases | Unit and integration tests |
| Deployment Guide | Application installation instructions |
| User Manual | Instructions for business users |
| Backup and Recovery Guide | Database maintenance procedures |
| Executable JAR | Deployable application |
| Git Repository | Complete project source code |

# 18. Conclusion

The Inventory and Production Management System will provide a centralized platform for managing product manufacturing, available stock, sales and business performance.

By integrating production, inventory and sales modules, the system will automatically maintain accurate stock information and reduce manual business operations.

The proposed Spring Boot, Thymeleaf and PostgreSQL architecture will provide a maintainable, secure and cost-effective foundation that can be expanded as the business grows.
