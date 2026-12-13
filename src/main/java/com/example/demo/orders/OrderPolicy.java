package com.example.demo.orders;
/** The small fulfilment workflow; checked on the server for every write. */
public final class OrderPolicy {
 private OrderPolicy() {}
 public static void check(String from, String to, boolean admin) {
  boolean allowed = ("NEW".equals(from) && "PROCESSING".equals(to))
    || ("PROCESSING".equals(from) && "SHIPPED".equals(to))
    || (admin && ("NEW".equals(from) || "PROCESSING".equals(from)) && "CANCELLED".equals(to));
  if (!allowed) throw new IllegalArgumentException("This status change is not allowed for your role.");
 }
}
