package com.example.foodorderapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class OrdersActivity extends AppCompatActivity {
    private RecyclerView ordersRecyclerView;
    private OrderAdapter orderAdapter;
    private List<Order> orderList;
    private DBHelper dbHelper;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_orders);
        setTitle("订单历史");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DBHelper(this);
        orderList = new ArrayList<>();

        ordersRecyclerView = findViewById(R.id.orders_recycler_view);
        emptyText = findViewById(R.id.empty_orders_text);

        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadOrdersFromDB();
    }

    //
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadOrdersFromDB() {
        orderList.clear();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor orderCursor = db.query(DBHelper.TABLE_ORDERS, null, null, null, null, null, DBHelper.KEY_ORDER_ID + " DESC");

        if (orderCursor.moveToFirst()) {
            do {
                int orderId = orderCursor.getInt(orderCursor.getColumnIndexOrThrow(DBHelper.KEY_ORDER_ID));
                String orderTime = orderCursor.getString(orderCursor.getColumnIndexOrThrow(DBHelper.KEY_ORDER_TIME));
                double totalPrice = orderCursor.getDouble(orderCursor.getColumnIndexOrThrow(DBHelper.KEY_TOTAL_PRICE));

                List<CartItem> items = new ArrayList<>();
                Cursor itemCursor = db.query(DBHelper.TABLE_ORDER_ITEMS, null,
                        DBHelper.KEY_ORDER_ID + "=?", new String[]{String.valueOf(orderId)},
                        null, null, null);

                if (itemCursor.moveToFirst()) {
                    do {
                        String foodName = itemCursor.getString(itemCursor.getColumnIndexOrThrow(DBHelper.KEY_FOOD_NAME));
                        double foodPrice = itemCursor.getDouble(itemCursor.getColumnIndexOrThrow(DBHelper.KEY_FOOD_PRICE));
                        int quantity = itemCursor.getInt(itemCursor.getColumnIndexOrThrow(DBHelper.KEY_QUANTITY));

                        Food food = new Food(0, foodName, foodPrice, 0, "", 0);
                        items.add(new CartItem(food, quantity));
                    } while (itemCursor.moveToNext());
                }
                itemCursor.close();

                orderList.add(new Order(orderId, orderTime, totalPrice, items));
            } while (orderCursor.moveToNext());
        }
        orderCursor.close();
        db.close();

        if (orderList.isEmpty()) {
            emptyText.setVisibility(View.VISIBLE);
            ordersRecyclerView.setVisibility(View.GONE);
        } else {
            emptyText.setVisibility(View.GONE);
            ordersRecyclerView.setVisibility(View.VISIBLE);
            orderAdapter = new OrderAdapter(orderList);
            ordersRecyclerView.setAdapter(orderAdapter);
        }
    }

    private class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {
        private List<Order> orderList;

        public OrderAdapter(List<Order> orderList) {
            this.orderList = orderList;
        }

        @NonNull
        @Override
        public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(OrdersActivity.this).inflate(R.layout.item_order, parent, false);
            return new OrderViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
            Order order = orderList.get(position);
            holder.orderId.setText("订单号：" + order.getId());
            holder.orderTime.setText("下单时间：" + order.getOrderTime());
            holder.totalPrice.setText("总计：¥" + String.format("%.2f", order.getTotalPrice()));

            // 构建订单详情文本
            StringBuilder details = new StringBuilder();
            for (CartItem item : order.getItems()) {
                details.append(item.getFood().getName())
                        .append(" x")
                        .append(item.getQuantity())
                        .append("  ¥")
                        .append(String.format("%.2f", item.getTotalPrice()))
                        .append("\n");
            }
            holder.orderDetails.setText(details.toString().trim());
        }

        @Override
        public int getItemCount() {
            return orderList.size();
        }

        public class OrderViewHolder extends RecyclerView.ViewHolder {
            TextView orderId;
            TextView orderTime;
            TextView totalPrice;
            TextView orderDetails;

            public OrderViewHolder(@NonNull View itemView) {
                super(itemView);
                orderId = itemView.findViewById(R.id.order_id);
                orderTime = itemView.findViewById(R.id.order_time);
                totalPrice = itemView.findViewById(R.id.order_total);
                orderDetails = itemView.findViewById(R.id.order_details);
            }
        }
    }
}