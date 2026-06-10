package com.example.foodorderapp;
import android.content.Context;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class MineFragment extends Fragment {
    private static final int REQUEST_CODE_PICK_IMAGE = 1;
    private ImageView ivAvatar;
    private TextView tvUsername;
    private LinearLayout llChangeUsername;
    private LinearLayout llLogout;
    private DBHelper dbHelper;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mine, container, false);

        dbHelper = new DBHelper(getContext());
        ivAvatar = view.findViewById(R.id.iv_avatar);
        tvUsername = view.findViewById(R.id.tv_username);
        llChangeUsername = view.findViewById(R.id.ll_change_username);
        llLogout = view.findViewById(R.id.ll_logout);

        loadUserInfo();

        ivAvatar.setOnClickListener(v -> pickImage());

        llChangeUsername.setOnClickListener(v -> showChangeUsernameDialog());

        llLogout.setOnClickListener(v -> logout());

        return view;
    }

    private void loadUserInfo() {
        int userId = SPUtil.getCurrentUserId(getContext());
        currentUser = dbHelper.getUserById(userId);
        if (currentUser != null) {
            tvUsername.setText(currentUser.getUsername());

            if (currentUser.getAvatarPath() != null && !currentUser.getAvatarPath().isEmpty()) {
                try {
                    FileInputStream fis = getContext().openFileInput(currentUser.getAvatarPath());
                    Bitmap bitmap = BitmapFactory.decodeStream(fis);
                    ivAvatar.setImageBitmap(bitmap);
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_CODE_PICK_IMAGE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContext().getContentResolver(), imageUri);
                String fileName = "avatar_" + currentUser.getId() + ".jpg";
                FileOutputStream fos = getContext().openFileOutput(fileName, Context.MODE_PRIVATE);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fos);
                fos.close();

                currentUser.setAvatarPath(fileName);
                dbHelper.updateUser(currentUser);

                ivAvatar.setImageBitmap(bitmap);
                Toast.makeText(getContext(), "头像更换成功", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(getContext(), "头像更换失败", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showChangeUsernameDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("修改用户名");

        final EditText input = new EditText(getContext());
        input.setText(currentUser.getUsername());
        builder.setView(input);

        builder.setPositiveButton("确定", (dialog, which) -> {
            String newUsername = input.getText().toString().trim();
            if (newUsername.isEmpty()) {
                Toast.makeText(getContext(), "用户名不能为空", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newUsername.equals(currentUser.getUsername())) {
                return;
            }

            if (dbHelper.isUsernameExists(newUsername)) {
                Toast.makeText(getContext(), "用户名已存在", Toast.LENGTH_SHORT).show();
                return;
            }

            currentUser.setUsername(newUsername);
            if (dbHelper.updateUser(currentUser)) {
                tvUsername.setText(newUsername);
                Toast.makeText(getContext(), "用户名修改成功", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "用户名修改失败", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("取消", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void logout() {
        SPUtil.clearLoginState(getContext());
        CartManager.getInstance().clearCart();
        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        getActivity().finish();
    }
}