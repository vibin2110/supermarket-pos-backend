package com.supermarket;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        ArrayList<CartItem> cart = new ArrayList<>();
        Scanner sc = new Scanner(System.in);

        while(true){

            System.out.println("Scan Barcode (or type exit):");
            String barcode = sc.nextLine();

            if(barcode.equalsIgnoreCase("exit")) break;

            Product p = ProductDAO.getProductByBarcode(barcode);

            if(p != null){

                cart.add(new CartItem(p.getName(), p.getPrice()));

                ProductDAO.reduceStock(barcode);
                ProductDAO.insertSale(barcode);

                System.out.println("Added to cart: " + p.getName());

            } else {
                System.out.println("Product Not Found");
            }
        }

        // BILL PRINT
        double total = 0;

        System.out.println("\n===== BILL =====");

        for(CartItem item : cart){
            System.out.println(item.getName() + " - ₹" + item.getPrice());
            total += item.getPrice();
        }

        System.out.println("------------------");
        System.out.println("TOTAL = ₹" + total);
    }
}
