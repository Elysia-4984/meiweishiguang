package com.example.foodorderapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {
    private RecyclerView cartRecyclerView;
    private CartAdapter cartAdapter;
    private TextView totalPriceText;
    private Button submitOrderButton;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        setTitle("购物车");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DBHelper(this);

        cartRecyclerView = findViewById(R.id.cart_recycler_view);
        totalPriceText = findViewById(R.id.total_price_text);
        submitOrderButton = findViewById(R.id.submit_order_button);

        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        updateCartUI();

        submitOrderButton.setOnClickListener(v -> submitOrder());
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateCartUI() {
        List<CartItem> cartItems = CartManager.getInstance().getCartItems();
        cartAdapter = new CartAdapter(cartItems);
        cartRecyclerView.setAdapter(cartAdapter);

        double totalPrice = CartManager.getInstance().getTotalPrice();
        totalPriceText.setText(String.format(getString(R.string.total_price), String.format("%.2f", totalPrice)));

        submitOrderButton.setEnabled(cartItems.size() > 0);
    }

    private void submitOrder() {
        List<CartItem> items = CartManager.getInstance().getCartItems();
        if (items == null || items.isEmpty()) {
            Toast.makeText(this, "购物车为空，无法提交订单", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalPrice = CartManager.getInstance().getTotalPrice();
        String orderTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());

        if (dbHelper == null) {
            dbHelper = new DBHelper(this);
        }
        long orderId = dbHelper.saveOrder(orderTime, totalPrice, items);

        if (orderId != -1) {
            Toast.makeText(this, R.string.order_success, Toast.LENGTH_SHORT).show();
            CartManager.getInstance().clearCart();

            Intent intent = new Intent(this, PaymentActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "订单提交失败", Toast.LENGTH_SHORT).show();
        }
    }

    private class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
        private List<CartItem> cartItems;

        public CartAdapter(List<CartItem> cartItems) {
            this.cartItems = cartItems;
        }

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(CartActivity.this).inflate(R.layout.item_cart, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            CartItem item = cartItems.get(position);
            holder.foodName.setText(item.getFood().getName());
            holder.foodPrice.setText("¥" + item.getFood().getPrice());
            holder.quantity.setText("x" + item.getQuantity());
            holder.itemTotal.setText("¥" + String.format("%.2f", item.getTotalPrice()));

            holder.deleteButton.setOnClickListener(v -> {
                CartManager.getInstance().removeItem(position);
                updateCartUI();
            });
        }

        @Override
        public int getItemCount() {
            return cartItems.size();
        }

        public class CartViewHolder extends RecyclerView.ViewHolder {
            TextView foodName;
            TextView foodPrice;
            TextView quantity;
            TextView itemTotal;
            Button deleteButton;

            public CartViewHolder(@NonNull View itemView) {
                super(itemView);
                foodName = itemView.findViewById(R.id.cart_food_name);
                foodPrice = itemView.findViewById(R.id.cart_food_price);
                quantity = itemView.findViewById(R.id.cart_quantity);
                itemTotal = itemView.findViewById(R.id.cart_item_total);
                deleteButton = itemView.findViewById(R.id.delete_button);
            }
        }
    }
}