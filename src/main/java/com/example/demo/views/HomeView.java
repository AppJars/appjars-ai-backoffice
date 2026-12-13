package com.example.demo.views;

import com.example.demo.orders.OrderService;
import com.example.demo.orders.OrderPolicy;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.*;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import jakarta.annotation.security.PermitAll;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

@Route("") @RouteAlias("orders") @RouteAlias("home") @PageTitle("Orders") @PermitAll
public class HomeView extends VerticalLayout {
 private final OrderService service;
 private final Grid<OrderService.Order> grid=new Grid<>();
 private final TextField search=new TextField("Search orders");
 private final ComboBox<String> status=new ComboBox<>("Status");
 private final DatePicker from=new DatePicker("From"), to=new DatePicker("To");
 private final Span count=new Span(), thresholdLabel=new Span();
 private final HorizontalLayout metrics=new HorizontalLayout();
 public HomeView(OrderService service) {
  this.service=service;
  addClassName("orders-page"); setSizeFull(); setPadding(false);
  Span kicker=new Span("TRAILHEAD SUPPLY  /  OPERATIONS"); kicker.addClassName("eyebrow");
  H1 title=new H1("Order workspace");
  Paragraph intro=new Paragraph("Keep fulfilment moving. Every status change leaves a trace.");
  Div heading=new Div(kicker,title,intro); heading.addClassName("page-heading");
  metrics.addClassName("metrics"); metrics.setWidthFull();
  search.setPlaceholder("Order number, customer or email"); search.setWidth("310px"); search.setClearButtonVisible(true); search.setValueChangeMode(ValueChangeMode.EAGER);
  status.setItems("NEW","PROCESSING","SHIPPED","CANCELLED"); status.setPlaceholder("All statuses"); status.setClearButtonVisible(true); status.setWidth("180px");
  from.setWidth("160px"); to.setWidth("160px");
  Button clear=new Button("Reset",e->{search.clear();status.clear();from.clear();to.clear();refresh();});
  Button refresh=new Button("Refresh",e->refresh());
  HorizontalLayout filters=new HorizontalLayout(search,status,from,to,clear,refresh); filters.setAlignItems(Alignment.END); filters.setWidthFull(); filters.setWrap(true); filters.addClassName("filters");
  search.addValueChangeListener(e->refresh()); status.addValueChangeListener(e->refresh()); from.addValueChangeListener(e->refresh());to.addValueChangeListener(e->refresh());
  grid.addColumn(OrderService.Order::number).setHeader("Order").setWidth("125px").setFlexGrow(0);
  grid.addComponentColumn(o->{Div d=new Div(new Span(o.customer()),new Span(o.email()));d.addClassName("customer-cell");return d;}).setHeader("Customer").setFlexGrow(2);
  grid.addColumn(OrderService.Order::date).setHeader("Placed on").setAutoWidth(true);
  grid.addColumn(o->money(o.total())).setHeader("Total · USD").setAutoWidth(true);
  grid.addComponentColumn(o->badge(o.status())).setHeader("Status").setAutoWidth(true);
  grid.addComponentColumn(o->{Span s=new Span(o.total().compareTo(service.threshold())>=0?"Priority":"Standard");s.addClassName(o.total().compareTo(service.threshold())>=0?"priority":"muted");return s;}).setHeader("Queue").setAutoWidth(true);
  grid.addComponentColumn(o->new Button("Open",e->open(o))).setHeader("").setWidth("95px").setFlexGrow(0);
  grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES);grid.setSizeFull();grid.setId("orders-grid");
  grid.addItemDoubleClickListener(e->open(e.getItem()));
  HorizontalLayout summary=new HorizontalLayout(count,thresholdLabel);summary.setWidthFull();summary.setJustifyContentMode(JustifyContentMode.BETWEEN);summary.addClassName("grid-summary");
  Div table=new Div(filters,summary,grid);table.addClassName("orders-table");table.setSizeFull();
  Span note=new Span("Demo workspace · Fictional orders · Built with AppJars");note.addClassName("workspace-note");
  add(heading,metrics,table,note);expand(table);refresh();
 }
 private static String money(BigDecimal n){return NumberFormat.getCurrencyInstance(Locale.US).format(n);}
 private static Span badge(String value){Span s=new Span(value.charAt(0)+value.substring(1).toLowerCase());s.addClassNames("status","status-"+value.toLowerCase());return s;}
 private Div metric(String label,String value){Div d=new Div(new Span(label),new H2(value));d.addClassName("metric");return d;}
 private void refresh(){
  List<OrderService.Order> all=service.all();
  metrics.removeAll(); metrics.add(metric("TOTAL ORDERS",String.valueOf(all.size())),metric("AWAITING FULFILMENT",String.valueOf(all.stream().filter(o->List.of("NEW","PROCESSING").contains(o.status())).count())),metric("PRIORITY ORDERS",String.valueOf(all.stream().filter(o->o.total().compareTo(service.threshold())>=0).count())));
  String q=search.getValue().trim().toLowerCase(Locale.ROOT);
  var filtered=all.stream().filter(o->(o.number()+" "+o.customer()+" "+o.email()).toLowerCase(Locale.ROOT).contains(q)).filter(o->status.isEmpty()||o.status().equals(status.getValue())).filter(o->from.isEmpty()||!o.date().isBefore(from.getValue())).filter(o->to.isEmpty()||!o.date().isAfter(to.getValue())).toList();
  grid.setItems(filtered);count.setText(filtered.isEmpty()?"No orders match these filters":filtered.size()+" orders");thresholdLabel.setText("Priority threshold: "+money(service.threshold()));
 }
 private void open(OrderService.Order original){
  var o=service.find(original.id()); Dialog dialog=new Dialog();dialog.setHeaderTitle("Order "+o.number());dialog.setWidth("680px");
  Div customer=new Div(new H3(o.customer()),new Paragraph(o.email()),new Paragraph(o.address())); customer.addClassName("detail-customer");
  HorizontalLayout metadata=new HorizontalLayout(new Span("Placed "+o.date()),badge(o.status()));metadata.setJustifyContentMode(JustifyContentMode.BETWEEN);metadata.setWidthFull();
  Grid<OrderService.Item> items=new Grid<>();items.addColumn(OrderService.Item::product).setHeader("Product").setFlexGrow(2);items.addColumn(OrderService.Item::quantity).setHeader("Qty").setWidth("70px").setFlexGrow(0);items.addColumn(i->money(i.total())).setHeader("Total");items.setItems(service.items(o.id()));items.setAllRowsVisible(true);
  H3 total=new H3("Order total  "+money(o.total()));
  ComboBox<String> next=new ComboBox<>("New status");
  var choices=List.of("PROCESSING","SHIPPED","CANCELLED").stream().filter(s->{try{OrderPolicy.check(o.status(),s,service.isAdmin());return true;}catch(IllegalArgumentException e){return false;}}).toList();
  next.setItems(choices);next.setWidthFull();next.setPlaceholder(choices.isEmpty()?"No further changes available":"Select next status");next.setEnabled(!choices.isEmpty());
  Span info=new Span("Changes are recorded in Activity Log with your username.");info.addClassName("muted");
  VerticalLayout content=new VerticalLayout(metadata,customer,items,total,next,info);content.setPadding(false);dialog.add(content);
  Button save=new Button("Save status",e->{try{service.changeStatus(o.id(),o.status(),next.getValue());dialog.close();refresh();Notification.show("Order "+o.number()+" updated",3000,Notification.Position.BOTTOM_START);}catch(IllegalArgumentException ex){Notification.show(ex.getMessage());}});save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);save.setEnabled(false);next.addValueChangeListener(e->save.setEnabled(!next.isEmpty()));
  dialog.getFooter().add(new Button("Close",e->dialog.close()),save);dialog.open();
 }
}
