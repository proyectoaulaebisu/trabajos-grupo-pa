package com.example.demo.Service;

import java.util.ArrayList;
import java.util.List;

public class CarritoTemporal {
    private List<ItemTemporal> items = new ArrayList<>();

    public void agregarItem(ItemTemporal item) {
        items.add(item);
    }

    public List<ItemTemporal> getItems() {
        return items;
    }
}
