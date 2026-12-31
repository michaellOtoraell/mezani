package com.ottech.mezani.hotel.model;


// Monthly prices in TZS. Change prices and limits here; the website reads them.
public enum Plan {
  BASIC(30_000, 30, 10, 1, false), SILVER(70_000, 100, 40, 5, true), GOLD(150_000, 10_000, 10_000, 1_000, true);

  public final int price, dishes, tables, staff;
  public final boolean sales;

  Plan(int price, int dishes, int tables, int staff, boolean sales) {
    this.price = price; this.dishes = dishes; this.tables = tables; this.staff = staff; this.sales = sales;
  }
}
