# Operations walkthrough

Use a training database for practice. The default period runs from the first of this month through today. The week starts Monday. Set both dates to compare an earlier period. Available and in-production quantities are always live. Gross sold counts confirmations. Net sold deducts approvals and reversals in their own period.

1. Sign in as owner. Set the business name in Settings. Add employee logins in Users. Staff can change their own password from the header.
2. Create a category and a product. Enter a unique SKU, unit, selling price and minimum. A blank cost makes affected profit estimates unknown. The product starts at zero. For existing stock use Inventory → Adjust stock → Post opening stock once. Use a reasoned adjustment for later corrections.
3. For a new product with no opening stock, create a batch of 100 and start it. Post 60 accepted, then 5 rejected. Available is 60 and 35 remain. Post 35 accepted to close the batch with 95 in stock. Cancellation closes only unfinished units.
4. Select Sales → New sale. Search the product, select it and enter 40 units. Add another line for a different product if needed. Choose a customer or leave blank. Save and review the draft before confirming. Stock becomes 55 for the first product. When a price changes cancel the draft and rebuild it. Record actual receipts using the payment method. Do not enter card numbers. Print the internal receipt from sale details.
5. Request a return on the sale for 5 resellable units. An administrator reviews it under Returns. Approval brings stock to 60. A damaged return creates a damage record without changing stock. A negative due amount indicates a refund owed. An administrator records that payment after issuing the refund. Use Damaged stock to remove 10 broken units from available stock. Selling the last 50 should show OUT_OF_STOCK.
6. Use Customers → Sales for purchase history. Use Expenses to classify amounts as OPERATING or IN_COGS. Void an erroneous expense with a reason and record a replacement. Review reports and audit history before closing the day. Follow the backup guide daily.

Use the search box to narrow large lists. Status filters take the exact uppercase status shown in the table. Numeric category and product filters use the IDs in the corresponding lists. Receipts are internal records. No GST or statutory invoices are generated.
