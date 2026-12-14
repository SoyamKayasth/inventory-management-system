# Traceability

ID | Requirement | Phase | Evidence
---|---|---|---
FR-AUTH-01 | Users shall log in using valid credentials. | 1 | Pending
FR-AUTH-02 | The system shall provide secure logout functionality. | 1 | Pending
FR-AUTH-03 | Passwords shall be stored using secure password hashing. | 1 | Pending
FR-AUTH-04 | The system shall support ADMIN and EMPLOYEE roles. | 1 | Pending
FR-AUTH-05 | The administrator shall create employee accounts. | 1 | Pending
FR-AUTH-06 | The administrator shall activate or deactivate accounts. | 1 | Pending
FR-AUTH-07 | Users shall be able to change their passwords. | 1 | Pending
FR-AUTH-08 | Unauthorized users shall be prevented from accessing restricted pages and APIs. | 1 | Pending
FR-AUTH-09 | The system shall provide password recovery or administrator-assisted password reset. | 1 | Pending
FR-DASH-01 | Display total registered products. | 6 | Pending
FR-DASH-02 | Display total manufactured quantity. | 6 | Pending
FR-DASH-03 | Display products currently in production. | 6 | Pending
FR-DASH-04 | Display available stock quantity. | 6 | Pending
FR-DASH-05 | Display total sold quantity. | 6 | Pending
FR-DASH-06 | Display low-stock products. | 6 | Pending
FR-DASH-07 | Display out-of-stock products. | 6 | Pending
FR-DASH-08 | Display damaged and defective quantities. | 6 | Pending
FR-DASH-09 | Display sales revenue and expenses. | 6 | Pending
FR-DASH-10 | Display recent sales and production activities. | 6 | Pending
FR-DASH-11 | Display monthly production and sales charts. | 6 | Pending
FR-DASH-12 | Provide date-based filtering. | 6 | Pending
FR-CAT-01 | Administrator shall create product categories. | 2 | Pending
FR-CAT-02 | Administrator shall update category information. | 2 | Pending
FR-CAT-03 | Users shall view available categories. | 2 | Pending
FR-CAT-04 | Category names shall be unique. | 2 | Pending
FR-CAT-05 | Categories containing historical product records shall not be permanently deleted. | 2 | Pending
FR-PROD-01 | Administrator shall add new products. | 2 | Pending
FR-PROD-02 | Administrator shall update product information. | 2 | Pending
FR-PROD-03 | Every product shall have a unique SKU. | 2 | Pending
FR-PROD-04 | Products shall be assigned to categories. | 2 | Pending
FR-PROD-05 | Users shall search products by name or SKU. | 2 | Pending
FR-PROD-06 | Administrator shall configure product selling prices. | 2 | Pending
FR-PROD-07 | Administrator shall configure minimum stock quantities. | 2 | Pending
FR-PROD-08 | Administrator shall upload product images. | 2 | Deferred
FR-PROD-09 | Administrator shall activate or deactivate products. | 2 | Pending
FR-PROD-10 | Products with transaction history shall not be permanently deleted. | 2 | Pending
FR-MFG-01 | Users shall create a new production batch. | 3 | Pending
FR-MFG-02 | Every production batch shall have a unique batch number. | 3 | Pending
FR-MFG-03 | Users shall select a product for manufacturing. | 3 | Pending
FR-MFG-04 | Users shall enter the planned production quantity. | 3 | Pending
FR-MFG-05 | Users shall record the production start date. | 3 | Pending
FR-MFG-06 | Users shall update production status. | 3 | Pending
FR-MFG-07 | Users shall record successfully manufactured quantities. | 3 | Pending
FR-MFG-08 | Users shall record rejected or defective quantities. | 3 | Pending
FR-MFG-09 | The system shall automatically add successfully completed quantities to inventory. | 3 | Pending
FR-MFG-10 | The system shall support partial production completion. | 3 | Pending
FR-MFG-11 | The system shall maintain production history. | 3 | Pending
FR-MFG-12 | Duplicate production completion shall be prevented. | 3 | Pending
FR-MFG-13 | The administrator shall cancel unfinished production batches. | 3 | Pending
FR-MFG-14 | Users shall record actual manufacturing costs. | 3 | Pending
FR-INV-01 | The system shall maintain available stock for every product. | 2 | Pending
FR-INV-02 | Completed production shall automatically increase available stock. | 2 | Pending
FR-INV-03 | Completed sales shall automatically decrease available stock. | 2 | Pending
FR-INV-04 | Approved resellable returns shall increase stock. | 2 | Pending
FR-INV-05 | Damaged stock shall decrease available stock. | 2 | Pending
FR-INV-06 | Negative stock shall not be permitted. | 2 | Pending
FR-INV-07 | The system shall identify low-stock products. | 2 | Pending
FR-INV-08 | The system shall identify out-of-stock products. | 2 | Pending
FR-INV-09 | Administrator shall perform manual stock adjustments with a reason. | 2 | Pending
FR-INV-10 | All stock changes shall be recorded in stock movement history. | 2 | Pending
FR-INV-11 | Users shall filter inventory by product, category and stock status. | 2 | Pending
FR-INV-12 | Administrator shall record initial opening stock. | 2 | Pending
FR-SALE-01 | Users shall create sales transactions. | 4 | Pending
FR-SALE-02 | Every sale shall have a unique invoice number. | 4 | Pending
FR-SALE-03 | A sale shall support multiple products. | 4 | Pending
FR-SALE-04 | The system shall validate available stock before confirming a sale. | 4 | Pending
FR-SALE-05 | The system shall calculate product subtotals. | 4 | Pending
FR-SALE-06 | The system shall calculate the total sales amount. | 4 | Pending
FR-SALE-07 | Users shall apply permitted discounts. | 4 | Pending
FR-SALE-08 | The system shall decrease available stock after sale confirmation. | 4 | Pending
FR-SALE-09 | The system shall record payment methods. | 4 | Pending
FR-SALE-10 | Users shall view sales history. | 4 | Pending
FR-SALE-11 | Users shall search sales by invoice number, customer or date. | 4 | Pending
FR-SALE-12 | The administrator shall cancel eligible sales through reversal transactions. | 4 | Pending
FR-SALE-13 | The system shall generate printable sales receipts. | 4 | Pending
FR-SALE-14 | The system shall support pending and completed payments. | 4 | Pending
FR-CUST-01 | Users shall register customers. | 7 | Pending
FR-CUST-02 | Users shall update customer information. | 7 | Pending
FR-CUST-03 | Users shall search customers. | 7 | Pending
FR-CUST-04 | The system shall maintain customer purchase history. | 7 | Pending
FR-CUST-05 | The system shall support walk-in customers without registration. | 7 | Pending
FR-RET-01 | Users shall record customer product returns. | 5 | Pending
FR-RET-02 | Returns shall reference original sales transactions. | 5 | Pending
FR-RET-03 | Returned quantity shall not exceed eligible sold quantity. | 5 | Pending
FR-RET-04 | Returns shall be classified as resellable or damaged. | 5 | Pending
FR-RET-05 | Approved resellable returns shall be added to inventory. | 5 | Pending
FR-RET-06 | Damaged returns shall not increase available stock. | 5 | Pending
FR-RET-07 | Users shall record damaged inventory with a reason. | 5 | Pending
FR-RET-08 | The system shall maintain return and damage history. | 5 | Pending
FR-RET-09 | Refund amounts shall be recorded where applicable. | 5 | Pending
FR-EXP-01 | Administrator shall record business expenses. | 7 | Pending
FR-EXP-02 | Administrator shall categorize expenses. | 7 | Pending
FR-EXP-03 | Expenses shall include amount, date and description. | 7 | Pending
FR-EXP-04 | Administrator shall view expense history. | 7 | Pending
FR-EXP-05 | The system shall generate expense summaries. | 7 | Pending
FR-EXP-06 | Expenses shall optionally be linked to production batches. | 7 | Pending
FR-REP-01 | Generate daily production reports. | 6 | Pending
FR-REP-02 | Generate weekly production reports. | 6 | Pending
FR-REP-03 | Generate monthly production reports. | 6 | Pending
FR-REP-04 | Generate sales reports. | 6 | Pending
FR-REP-05 | Generate current inventory reports. | 6 | Pending
FR-REP-06 | Generate low-stock and out-of-stock reports. | 6 | Pending
FR-REP-07 | Generate product-wise sales reports. | 6 | Pending
FR-REP-08 | Generate expense reports. | 6 | Pending
FR-REP-09 | Generate estimated profit reports. | 6 | Pending
FR-REP-10 | Support custom date range filtering. | 6 | Pending
FR-REP-11 | Export reports to Excel or CSV. | 6 | Deferred
FR-REP-12 | Export reports to PDF. | 6 | Deferred
FR-REP-13 | Display graphical reports using Chart.js. | 6 | Pending
FR-NOT-01 | Display low-stock alerts. | 6 | Pending
FR-NOT-02 | Display out-of-stock alerts. | 6 | Pending
FR-NOT-03 | Display pending production batches. | 6 | Pending
FR-NOT-04 | Display pending payment alerts. | 6 | Deferred
FR-NOT-05 | Support email notifications. | 6 | Deferred
FR-AUD-01 | Record important business operations. | 7 | Pending
FR-AUD-02 | Record the user responsible for stock changes. | 7 | Pending
FR-AUD-03 | Record transaction timestamps. | 7 | Pending
FR-AUD-04 | Preserve historical transaction records. | 7 | Pending
FR-AUD-05 | Support PostgreSQL database backups. | 7 | Pending
FR-AUD-06 | Provide a documented database restoration procedure. | 7 | Pending
NFR-PER-01 | Normal application pages should load within 2 seconds under the defined test environment. | 8 | Pending
NFR-PER-02 | Standard database operations should complete within 1 second under normal load. | 8 | Pending
NFR-PER-03 | The system should initially support at least 10,000 product records. | 8 | Pending
NFR-PER-04 | The system should support at least 20 concurrent users. | 8 | Pending
NFR-PER-05 | Large tables shall support pagination and filtering. | 8 | Pending
NFR-SEC-01 | The application shall implement Spring Security. | 8 | Pending
NFR-SEC-02 | Passwords shall be hashed using BCrypt or an equivalent secure algorithm. | 8 | Pending
NFR-SEC-03 | Restricted operations shall require appropriate permissions. | 8 | Pending
NFR-SEC-04 | All user inputs shall be validated on the server. | 8 | Pending
NFR-SEC-05 | Database queries shall use safe parameter binding. | 8 | Pending
NFR-SEC-06 | The system shall implement CSRF protection for session-based requests. | 8 | Pending
NFR-SEC-07 | Database credentials shall be stored outside source code. | 8 | Pending
NFR-SEC-08 | Production deployment shall use HTTPS. | 8 | Pending
NFR-SEC-09 | Inactive sessions shall expire automatically. | 8 | Pending
NFR-SEC-10 | Login attempts shall be protected against excessive repeated failures. | 8 | Pending
NFR-REL-01 | Inventory transactions shall maintain data consistency. | 8 | Pending
NFR-REL-02 | Production and sales operations shall use database transactions. | 8 | Pending
NFR-REL-03 | Failed transactions shall be rolled back. | 8 | Pending
NFR-REL-04 | Concurrent sales shall not create negative inventory. | 8 | Pending
NFR-REL-05 | Duplicate transaction submissions shall be prevented. | 8 | Pending
NFR-REL-06 | Database constraints shall protect critical business records. | 8 | Pending
NFR-USA-01 | The application shall provide a simple and clean interface. | 8 | Pending
NFR-USA-02 | The interface shall be responsive on desktop, tablet and mobile browsers. | 8 | Pending
NFR-USA-03 | Forms shall display meaningful validation messages. | 8 | Pending
NFR-USA-04 | Destructive operations shall require confirmation. | 8 | Pending
NFR-USA-05 | Inventory status shall use clear text labels and visual indicators. | 8 | Pending
NFR-USA-06 | Navigation shall remain consistent across all modules. | 8 | Pending
NFR-MAIN-01 | The system shall follow layered architecture. | 8 | Pending
NFR-MAIN-02 | Business logic shall be maintained in service classes. | 8 | Pending
NFR-MAIN-03 | Controllers shall not directly implement complex business logic. | 8 | Pending
NFR-MAIN-04 | DTOs shall be used for request and response data. | 8 | Pending
NFR-MAIN-05 | Flyway shall manage database schema migrations. | 8 | Pending
NFR-MAIN-06 | Critical business logic shall have automated tests. | 8 | Pending
NFR-MAIN-07 | Source code shall be maintained using Git. | 8 | Pending
NFR-MAIN-08 | Centralized exception handling shall be implemented. | 8 | Pending
NFR-BCK-01 | Database backups should be performed daily. | 8 | Pending
NFR-BCK-02 | Backup files shall be stored securely. | 8 | Pending
NFR-BCK-03 | Database recovery procedures shall be documented and tested. | 8 | Pending
NFR-BCK-04 | An initial recovery point objective of 24 hours is proposed. | 8 | Pending
NFR-BCK-05 | An initial recovery time objective of 4 hours is proposed. | 8 | Pending
BR-01 | Every product shall have a unique SKU. | 8 | Pending
BR-02 | Every production batch shall have a unique batch number. | 8 | Pending
BR-03 | Every confirmed sale shall have a unique invoice number. | 8 | Pending
BR-04 | Planned production shall not increase available inventory. | 8 | Pending
BR-05 | Only successfully manufactured quantities shall increase inventory. | 8 | Pending
BR-06 | Rejected manufacturing quantities shall not increase inventory. | 8 | Pending
BR-07 | Completed, rejected and cancelled quantities shall not exceed the planned quantity. | 8 | Pending
BR-08 | Sales quantities shall not exceed available stock. | 8 | Pending
BR-09 | Available inventory shall never become negative. | 8 | Pending
BR-10 | All inventory changes shall have corresponding stock movement records. | 8 | Pending
BR-11 | Resellable returns shall increase inventory only after approval. | 8 | Pending
BR-12 | Damaged returns shall not increase available inventory. | 8 | Pending
BR-13 | Manual inventory adjustments shall require administrator permission and a reason. | 8 | Pending
BR-14 | Historical transactions shall not be permanently deleted. | 8 | Pending
BR-15 | Confirmed sales shall be corrected through returns or reversal transactions. | 8 | Pending
BR-16 | Production and inventory updates shall occur within the same database transaction. | 8 | Pending
BR-17 | Sales and inventory updates shall occur within the same database transaction. | 8 | Pending
BR-18 | Historical selling prices and recorded unit costs shall remain unchanged when master prices change. | 8 | Pending
BR-19 | The system shall prevent duplicate production and sales transactions. | 8 | Pending
BR-20 | Deactivated products shall not be used in new production batches or sales. | 8 | Pending
BR-21 | Cancelled production shall not remove previously completed stock. | 8 | Pending
BR-22 | Concurrent transactions shall use appropriate database locking or concurrency controls. | 8 | Pending
BR-23 | Monetary values shall use Java BigDecimal and PostgreSQL NUMERIC data types. | 8 | Pending
BR-24 | Stock status shall be calculated from actual inventory quantity. | 8 | Pending
BR-25 | Refunds and sale reversals shall not be counted twice in reports. | 8 | Pending
TC-01 | Login using valid credentials | 8 | Pending
TC-02 | Login using incorrect credentials | 8 | Pending
TC-03 | Create product with a unique SKU | 8 | Pending
TC-04 | Create duplicate SKU | 8 | Pending
TC-05 | Start production for 100 units | 8 | Pending
TC-06 | Complete 60 units | 8 | Pending
TC-07 | Reject 5 units during production | 8 | Pending
TC-08 | Check remaining production | 8 | Pending
TC-09 | Complete remaining 35 units | 8 | Pending
TC-10 | Submit the same completion twice | 8 | Pending
TC-11 | Sell 40 units | 8 | Pending
TC-12 | Attempt to sell 60 units | 8 | Pending
TC-13 | Approve return of 5 resellable units | 8 | Pending
TC-14 | Record 10 damaged stock units | 8 | Pending
TC-15 | Sell remaining 50 units | 8 | Pending
TC-16 | Employee attempts restricted admin action | 8 | Pending
TC-17 | Two users attempt to sell the last unit | 8 | Pending
TC-18 | Database operation fails during sale | 8 | Pending
TC-19 | Generate monthly sales report | 8 | Pending
TC-20 | Restore a valid database backup | 8 | Pending
