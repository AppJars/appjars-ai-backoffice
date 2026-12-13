package com.example.demo.orders;

import com.appjars.activitylog.business.service.ActivityLogService;
import com.appjars.configurationmanager.model.*;
import com.appjars.configurationmanager.service.SystemConfigurationService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@SpringBootTest(properties={"vaadin.launch-browser=false", "spring.datasource.url=jdbc:h2:mem:order-test;DB_CLOSE_DELAY=-1"})
class OrderIntegrationTest {
 @Autowired OrderService orders;
 @Autowired ActivityLogService audit;
 @Autowired SystemConfigurationService settings;
 @Autowired com.appjars.usermanager.service.AccessRuleService rules;
 @Autowired com.appjars.usermanager.service.AuthorityService roles;
 @Test void adminRoutesAreDeniedByActualAccessRules(){
  var support=java.util.Set.of(roles.findByName("SUPPORT").orElseThrow());
  var admin=java.util.Set.of(roles.findByName("ADMIN").orElseThrow());
  for(String path:List.of("um/users","um/roles","dm/list","cfg/system","cfg/user/list","al/activitylog","al/extractors")) {
   assertEquals(com.appjars.usermanager.model.AccessDecision.DENY,rules.getRuleDecision(path,support),path);
   assertEquals(com.appjars.usermanager.model.AccessDecision.GRANT,rules.getRuleDecision(path,admin),path);
  }
 }
 void login(String role){SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(role.toLowerCase(),"unused",List.of(new SimpleGrantedAuthority(role))));}
 @AfterEach void clear(){SecurityContextHolder.clearContext();}
 @Test void demoTotalsAndStatusWritesUseRealServices(){
  login("SUPPORT"); assertEquals(40,orders.all().size());
  orders.all().forEach(o->assertEquals(0,o.total().compareTo(orders.items(o.id()).stream().map(OrderService.Item::total).reduce(BigDecimal.ZERO,BigDecimal::add))));
  var order=orders.all().stream().filter(o->o.status().equals("NEW")).findFirst().orElseThrow();
  long before=audit.countLogs(null);
  assertThrows(IllegalArgumentException.class,()->orders.changeStatus(order.id(),"NEW","CANCELLED"));
  assertEquals("NEW",orders.find(order.id()).status());assertEquals(before,audit.countLogs(null));
  orders.changeStatus(order.id(),"NEW","PROCESSING");
  assertEquals("PROCESSING",orders.find(order.id()).status());assertEquals(before+1,audit.countLogs(null));
  assertTrue(audit.getLogs(0,100,null,List.of()).anyMatch(l->l.getDetail().contains(order.number()) && l.getDetail().contains("NEW → PROCESSING") && l.getDetail().contains("actor=support")));
  assertThrows(IllegalArgumentException.class,()->orders.changeStatus(order.id(),"NEW","PROCESSING"));
  assertEquals(before+1,audit.countLogs(null));
 }
 @Test void configurationChangesAreVisibleWithoutRestart(){
  login("ADMIN");
  var config=settings.findAll().stream().filter(c->c.getName().equals("operations.priorityThreshold")).findFirst().orElseThrow();
  var value=new ConfigurationValueDto();value.setType(ConfigurationType.BIG_DECIMAL);value.setDecimalValue(new BigDecimal("100"));value.setEditorUsername("admin");
  settings.addValue(config,value);
  assertEquals(0,new BigDecimal("100").compareTo(orders.threshold()));
  settings.restoreDefaults(config,"admin");
  assertEquals(0,new BigDecimal("250").compareTo(orders.threshold()));
 }
 @Test void unauthenticatedCallsAreRejected(){
  SecurityContextHolder.clearContext();
  assertThrows(org.springframework.security.access.AccessDeniedException.class,()->orders.all());
  assertThrows(org.springframework.security.access.AccessDeniedException.class,()->orders.changeStatus(1,"NEW","PROCESSING"));
 }
}
