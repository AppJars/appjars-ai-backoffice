package com.example.demo.orders;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class OrderPolicyTest {
 @Test void staffCanFulfilButNotCancel() {
  assertDoesNotThrow(() -> OrderPolicy.check("NEW", "PROCESSING", false));
  assertDoesNotThrow(() -> OrderPolicy.check("PROCESSING", "SHIPPED", false));
  assertThrows(IllegalArgumentException.class, () -> OrderPolicy.check("NEW", "CANCELLED", false));
 }
 @Test void terminalStatesCannotBeChangedEvenByAdmin() {
  assertThrows(IllegalArgumentException.class, () -> OrderPolicy.check("CANCELLED", "SHIPPED", true));
  assertThrows(IllegalArgumentException.class, () -> OrderPolicy.check("SHIPPED", "CANCELLED", true));
  assertThrows(IllegalArgumentException.class, () -> OrderPolicy.check("NEW", "SHIPPED", true));
  assertDoesNotThrow(() -> OrderPolicy.check("NEW", "CANCELLED", true));
 }
}
