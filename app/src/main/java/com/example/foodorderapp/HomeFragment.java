package com.example.foodorderapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment implements FoodAdapter.OnAddToCartListener, CategoryAdapter.OnCategoryClickListener {
    private RecyclerView categoryRecyclerView;
    private RecyclerView foodRecyclerView;
    private CategoryAdapter categoryAdapter;
    private FoodAdapter foodAdapter;
    private List<Category> categoryList;
    private List<Food> allFoodList;
    private List<Food> currentFoodList;

    private static final int CATEGORY_STAPLE = 1;
    private static final int CATEGORY_HOT = 2;
    private static final int CATEGORY_SNACK = 3;
    private static final int CATEGORY_DRINK = 4;
    private static final int CATEGORY_DESSERT = 5;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_main, container, false);

        initCategoryData();
        initAllFoodData();
        currentFoodList = filterFoodByCategory(CATEGORY_STAPLE);

        categoryRecyclerView = view.findViewById(R.id.category_recycler_view);
        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        categoryAdapter = new CategoryAdapter(getContext(), categoryList, this);
        categoryRecyclerView.setAdapter(categoryAdapter);

        foodRecyclerView = view.findViewById(R.id.food_recycler_view);
        foodRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        foodAdapter = new FoodAdapter(getContext(), currentFoodList, this);
        foodRecyclerView.setAdapter(foodAdapter);

        return view;
    }

    private void initCategoryData() {
        categoryList = new ArrayList<>();
        categoryList.add(new Category(CATEGORY_STAPLE, "主食"));
        categoryList.add(new Category(CATEGORY_HOT, "热菜"));
        categoryList.add(new Category(CATEGORY_SNACK, "小吃"));
        categoryList.add(new Category(CATEGORY_DRINK, "饮品"));
        categoryList.add(new Category(CATEGORY_DESSERT, "甜点"));
    }

    private void initAllFoodData() {
        allFoodList = new ArrayList<>();

        allFoodList.add(new Food(1, "白米饭", 2.0, R.drawable.rice, "香喷喷的白米饭", CATEGORY_STAPLE));
        allFoodList.add(new Food(2, "牛肉面", 15.0, R.drawable.niuroumian, "劲道面条配大块牛肉", CATEGORY_STAPLE));
        allFoodList.add(new Food(3, "蛋炒饭", 12.0, R.drawable.danchaofan, "粒粒分明的蛋炒饭", CATEGORY_STAPLE));
        allFoodList.add(new Food(4, "炸酱面", 13.0, R.drawable.noodles, "老北京炸酱面", CATEGORY_STAPLE));
        allFoodList.add(new Food(5, "牛肉汉堡", 18.0, R.drawable.burger, "双层牛肉饼配芝士", CATEGORY_STAPLE));


        allFoodList.add(new Food(6, "红烧肉", 28.0, R.drawable.hongshaorou, "肥而不腻红烧肉", CATEGORY_HOT));
        allFoodList.add(new Food(7, "宫保鸡丁", 22.0, R.drawable.gongbaojiding, "经典川菜宫保鸡丁", CATEGORY_HOT));
        allFoodList.add(new Food(8, "麻婆豆腐", 16.0, R.drawable.mapodoufu, "麻辣鲜香麻婆豆腐", CATEGORY_HOT));
        allFoodList.add(new Food(9, "鱼香肉丝", 20.0, R.drawable.yuxiangrousi, "酸甜可口鱼香肉丝", CATEGORY_HOT));
        allFoodList.add(new Food(10, "番茄炒蛋", 14.0, R.drawable.fanqiechaodan, "家常番茄炒蛋", CATEGORY_HOT));


        allFoodList.add(new Food(11, "炸薯条", 8.0, R.drawable.zhashutiao, "香脆炸薯条", CATEGORY_SNACK));
        allFoodList.add(new Food(12, "炸鸡块", 12.0, R.drawable.zhajikuai, "外酥里嫩炸鸡块", CATEGORY_SNACK));
        allFoodList.add(new Food(13, "春卷", 10.0, R.drawable.chunjuan, "酥脆春卷", CATEGORY_SNACK));
        allFoodList.add(new Food(14, "烤鸡翅", 15.0, R.drawable.kaojichi, "秘制烤鸡翅", CATEGORY_SNACK));


        allFoodList.add(new Food(15, "可乐", 5.0, R.drawable.cola, "冰爽可口可乐", CATEGORY_DRINK));
        allFoodList.add(new Food(16, "鲜榨果汁", 8.0, R.drawable.juice, "新鲜水果榨制", CATEGORY_DRINK));
        allFoodList.add(new Food(17, "美式咖啡", 12.0, R.drawable.coffee, "现磨美式咖啡", CATEGORY_DRINK));
        allFoodList.add(new Food(18, "珍珠奶茶", 10.0, R.drawable.zhenzhunaicha, "Q弹珍珠奶茶", CATEGORY_DRINK));
        allFoodList.add(new Food(19, "柠檬茶", 7.0, R.drawable.ningmengcha, "清爽柠檬茶", CATEGORY_DRINK));


        allFoodList.add(new Food(20, "提拉米苏", 18.0, R.drawable.tilamisu, "经典意式甜点", CATEGORY_DESSERT));
        allFoodList.add(new Food(21, "芝士蛋糕", 16.0, R.drawable.zhishidangao, "浓郁芝士蛋糕", CATEGORY_DESSERT));
        allFoodList.add(new Food(22, "冰淇淋", 10.0, R.drawable.xiangcaobingqilin, "香草冰淇淋", CATEGORY_DESSERT));
    }

    private List<Food> filterFoodByCategory(int categoryId) {
        return allFoodList.stream()
                .filter(food -> food.getCategoryId() == categoryId)
                .collect(Collectors.toList());
    }

    @Override
    public void onCategoryClick(int categoryId) {
        currentFoodList.clear();
        currentFoodList.addAll(filterFoodByCategory(categoryId));
        foodAdapter.notifyDataSetChanged();
        foodRecyclerView.scrollToPosition(0);
    }

    @Override
    public void onAddToCart(Food food) {
        CartManager.getInstance().addItem(food);
        Toast.makeText(getContext(), food.getName() + " 已加入购物车", Toast.LENGTH_SHORT).show();
    }
}