create view products_on_hand as
select p.id,p.sku,p.name,c.name category,p.category_id,p.unit,p.selling_price,p.minimum_stock,
       i.available_quantity,case when i.available_quantity=0 then 'OUT_OF_STOCK'
       when i.available_quantity<=p.minimum_stock then 'LOW_STOCK' else 'IN_STOCK' end status,
       p.active,i.last_updated,p.description
from products p join inventory i on i.product_id=p.id join categories c on c.id=p.category_id;

create view events(product_id,event_time,manufactured,rejected,sold,returned,reversed,damaged,revenue,cost) as
select b.product_id,e.recorded_at,e.accepted_quantity,e.rejected_quantity,0,0,0,0,0,0
from production_entries e join production_batches b on b.id=e.batch_id
union all
select product_id,s.sale_date,0,0,i.quantity,0,0,0,i.subtotal-allocated_discount,i.quantity*unit_cost
from sales s join sale_items i on s.id=i.sale_id where sale_date is not null
union all
select product_id,s.cancelled_at,0,0,0,0,i.quantity,0,allocated_discount-i.subtotal,-i.quantity*unit_cost
from sales s join sale_items i on s.id=i.sale_id where sale_date is not null and cancelled_at is not null
union all
select i.product_id,r.approved_at,0,0,0,t.quantity,0,0,-t.allocated_refund,
       case when condition='RESELLABLE' then -t.quantity*i.unit_cost else 0 end
from product_returns r join return_items t on t.return_id=r.id join sale_items i on i.id=t.sale_item_id
where return_status='APPROVED'
union all
select product_id,recorded_at,0,0,0,0,0,quantity,0,0 from damage_records;
