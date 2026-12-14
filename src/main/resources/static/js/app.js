"use strict";
const $ = selector => document.querySelector(selector);
const problem = $("#problem");
if (sessionStorage.getItem("ipms.saved")) {
  sessionStorage.removeItem("ipms.saved");
  problem.className="saved";
  problem.textContent="Saved successfully";
}
$("#menu").onclick = () => document.body.classList.toggle("toggle");
$("#print")?.addEventListener("click", () => window.print());
for (const [id, delta] of [["prev",-1],["next",1]]) {
  document.getElementById(id)?.addEventListener("click", () => {
    const url = new URL(location.href);
    url.searchParams.set("page", Math.max(0,Number(url.searchParams.get("page"))+delta));
    location.assign(url);
  });
}
function estimate() {
  if (!$("#estimate")) return;
  let total=0;
  document.querySelectorAll(".line").forEach(line => {
    total += Number(line.querySelector("select").selectedOptions[0]?.dataset.price || 0) * Number(line.querySelector("input[type=number]").value);
  });
  $("#estimate").textContent = "Estimate ₹"+(total-Number($("[name=discount]").value)).toFixed(2);
}
function lookup(input) {
  const select=input.nextElementSibling;
  const source=input.dataset.source;
  let controller;
  async function search(initial) {
    controller?.abort();
    controller=new AbortController();
    const params=new URLSearchParams({size:100,q:input.value});
    if (source!=="production") params.set("active","true");
    select.disabled=true;
    try {
      const response=await fetch("/api/"+source+"?"+params,{signal:controller.signal});
      if (!response.ok) throw Error();
      const data=await response.json();
      select.length=1;
      for (const row of data.rows) {
        const label=source==="products"?row.sku+" · "+row.name+" · "+row.available_quantity+" available · ₹"+row.selling_price:row.batch_number||row.name;
        const option=new Option(label,row.id);
        option.dataset.price=row.selling_price;
        select.add(option);
      }
      if(initial && select.dataset.value) {
        if (![...select.options].some(o=>o.value===select.dataset.value))select.add(new Option("Current #"+select.dataset.value,select.dataset.value));
        select.value=select.dataset.value;
      }
      select.disabled=false;
      estimate();
    } catch(e) {
      if(e.name!=="AbortError")problem.textContent="Could not load choices. Reload the page and check your session.";
    }
  }
  let timer;
  input.oninput=()=>{clearTimeout(timer);timer=setTimeout(()=>search(false),250);};
  search(true);
}
document.querySelectorAll(".lookup").forEach(lookup);
document.addEventListener("input",estimate);
$("#add")?.addEventListener("click",()=>{
  const line=$(".line").cloneNode(true);
  line.querySelector(".lookup").value="";
  line.querySelector("[type=number]").value=1;
  $("#lines").append(line);
  lookup(line.querySelector(".lookup"));
});
$("#lines")?.addEventListener("click",event=>{
  if(event.target.matches(".remove") && document.querySelectorAll(".line").length>1) {
    event.target.closest(".line").remove();
    estimate();
  }
});
document.querySelectorAll('form[method="post"]').forEach(form=>{
  if(form.action.endsWith("/logout"))return;
  form.onsubmit=async event=>{
    event.preventDefault();
    if(form.querySelector("select:disabled"))return;
    if(form.dataset.confirm && !confirm("Confirm this transaction?"))return;
    const submit=event.submitter;
    if(submit)submit.disabled=true;
    problem.className="";
    problem.textContent="Saving…";
    try{
      const response=await fetch(form.action,{method:"POST",body:new URLSearchParams(new FormData(form))});
      if(response.redirected && response.ok){
        if(!response.url.endsWith("/login"))sessionStorage.setItem("ipms.saved","1");
        location.assign(response.url);return;
      }
      const doc=new DOMParser().parseFromString(await response.text(),"text/html");
      problem.textContent=doc.querySelector("p")?.textContent || "Could not save. Check the form and try again.";
    }catch(e){problem.textContent="Connection interrupted. Retry without changing the form.";}
    if(submit)submit.disabled=false;
    problem.scrollIntoView();
  };
});
if ($("#trend") && window.Chart) {
  new Chart($("#trend"),{type:"bar",data:{labels:series.map(row=>String(row.period).slice(0,10)),datasets:[
    {label:"Manufactured",data:series.map(r=>r.manufactured),backgroundColor:"#097e80"},
    {label:"Gross sold",data:series.map(r=>r.gross_sold),backgroundColor:"#3461bc"}]}});
  new Chart($("#stock"),{type:"bar",data:{labels:["In stock","Low","Out"],datasets:[
    {label:"Products",data:[balances.active_products-balances.low_stock-balances.out_of_stock,balances.low_stock,balances.out_of_stock],backgroundColor:["#138786","#dd9922","#b24451"]}]}});
}
