create view sale_balances as
select *,net-paid due from (
    select s.id,
        case when sale_status in ('CANCELLED','DRAFT') then 0 else total_amount -
        coalesce((select sum(refund_amount) from product_returns r where r.sale_id=s.id and return_status='APPROVED'),0) end net,
        coalesce((select sum(case when kind='RECEIPT' then amount else -amount end) from payments p where p.sale_id=s.id),0) paid
    from sales s
) balances;
