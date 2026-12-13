package com.example.demo.seed;
import com.appjars.configurationmanager.model.*;
import com.appjars.configurationmanager.service.SystemConfigurationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ApplicationArguments;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component @Order(50)
public class ShopSeeder implements ApplicationRunner {
 private final JdbcTemplate jdbc; private final SystemConfigurationService settings;
 public ShopSeeder(JdbcTemplate jdbc,SystemConfigurationService settings){this.jdbc=jdbc;this.settings=settings;}
 @org.springframework.transaction.annotation.Transactional
 public void run(ApplicationArguments args) {
  jdbc.execute("create table if not exists shop_order(id integer primary key, number varchar(30) unique, customer varchar(100), email varchar(100), address varchar(200), placed_on date, status varchar(20), total decimal(12,2))");
  jdbc.execute("create table if not exists shop_item(id integer primary key, order_id integer references shop_order(id), product varchar(100), quantity integer, price decimal(12,2))");
  if(jdbc.queryForObject("select count(*) from shop_order",Integer.class)==0){
   String[] names={"Emma Wilson","Lucas Martin","Sofia Chen","Oliver Brown","Mia Patel","Noah Garcia","Amelia Davis","Liam Anderson"};
   String[] products={"Summit daypack 28L","Ridge trail shoes","Alpine shell jacket","Camp enamel mug","Trail headlamp","Basecamp tent 2P"};
   String[] prices={"89.00","135.00","179.00","18.00","42.00","289.00"};
   String[] cities={"Portland, OR 97205","Denver, CO 80202","Seattle, WA 98101","Austin, TX 78701"};
   for(int i=1;i<=40;i++) {
    int product=(i-1)%6, qty=i%4==0?2:1;
    BigDecimal price=new BigDecimal(prices[product]);
    BigDecimal total=price.multiply(BigDecimal.valueOf(qty)).add(new BigDecimal("18.00"));
    String status=i%9==0?"CANCELLED":i%3==0?"SHIPPED":i%3==2?"PROCESSING":"NEW";
    jdbc.update("insert into shop_order(id,number,customer,email,address,placed_on,status,total) values(?,?,?,?,?,?,?,?)",i,"TS-"+(1040+i),names[(i-1)%8],"customer"+i+"@example.com",(120+i)+" Cedar Street, "+cities[(i-1)%4],LocalDate.of(2026,12,13).minusDays((i-1)/3),status,total);
    jdbc.update("insert into shop_item values(?,?,?,?,?)",i*2,i,products[product],qty,price);
    jdbc.update("insert into shop_item values(?,?,?,?,?)",i*2+1,i,"Camp enamel mug",1,new BigDecimal("18.00"));
   }
  }
  if(settings.findConfigValue("operations.priorityThreshold").isEmpty()) {
   ConfigurationValueDto value=new ConfigurationValueDto(); value.setType(ConfigurationType.BIG_DECIMAL); value.setDecimalValue(new BigDecimal("250")); value.setEditorUsername("admin");
   SystemConfigurationDto config=new SystemConfigurationDto(); config.setName("operations.priorityThreshold"); config.setDescription("Orders at or above this USD amount receive a Priority badge. Refresh Orders after changing it."); config.setType(ConfigurationType.BIG_DECIMAL); config.setDefaultValue(value); config.setValuesHistory(new ArrayList<>()); settings.save(config);
  }
 }
}
