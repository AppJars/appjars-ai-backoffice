package com.example.demo.orders;

import com.appjars.activitylog.model.AuditLevel;
import com.appjars.activitylog.business.service.ActivityLogService;
import com.appjars.configurationmanager.service.SystemConfigurationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
 public record Order(int id, String number, String customer, String email, String address,
    LocalDate date, String status, BigDecimal total) {}
 public record Item(String product, int quantity, BigDecimal price) {
  public BigDecimal total() { return price.multiply(BigDecimal.valueOf(quantity)); }
 }
 private final JdbcTemplate jdbc;
 private final ActivityLogService audit;
 private final SystemConfigurationService settings;
 public OrderService(JdbcTemplate jdbc, ActivityLogService audit, SystemConfigurationService settings) {
  this.jdbc=jdbc; this.audit=audit; this.settings=settings;
 }
 private Authentication actor() {
  Authentication a=SecurityContextHolder.getContext().getAuthentication();
  if(a==null || !a.isAuthenticated() || a.getAuthorities().stream().noneMatch(r -> List.of("ADMIN","SUPPORT","ROLE_ADMIN","ROLE_SUPPORT").contains(r.getAuthority())))
   throw new org.springframework.security.access.AccessDeniedException("An operations role is required");
  return a;
 }
 public boolean isAdmin() { return actor().getAuthorities().stream().anyMatch(r -> List.of("ADMIN","ROLE_ADMIN").contains(r.getAuthority())); }
 public BigDecimal threshold() { return settings.getConfigValue("operations.priorityThreshold",BigDecimal.class).orElse(new BigDecimal("250")); }
 public List<Order> all() {
  actor();
  return jdbc.query("select * from shop_order order by placed_on desc, id", (r,n)->new Order(r.getInt("id"),r.getString("number"),r.getString("customer"),r.getString("email"),r.getString("address"),r.getDate("placed_on").toLocalDate(),r.getString("status"),r.getBigDecimal("total")));
 }
 public Order find(int id) { return all().stream().filter(o->o.id()==id).findFirst().orElseThrow(); }
 public List<Item> items(int id) { actor(); return jdbc.query("select * from shop_item where order_id=? order by id",(r,n)->new Item(r.getString("product"),r.getInt("quantity"),r.getBigDecimal("price")),id); }
 @Transactional
 public void changeStatus(int id, String expected, String next) {
  Authentication a=actor();
  Order current=find(id);
  if(!current.status().equals(expected)) throw new IllegalArgumentException("This order changed. Close and reopen it.");
  OrderPolicy.check(current.status(),next,isAdmin());
  if(jdbc.update("update shop_order set status=? where id=? and status=?",next,id,expected)!=1)
   throw new IllegalArgumentException("This order changed. Close and reopen it.");
  audit.log("operations.orders", "Order "+current.number()+" | "+expected+" → "+next+" | actor="+a.getName(), AuditLevel.INFO);
 }
}
