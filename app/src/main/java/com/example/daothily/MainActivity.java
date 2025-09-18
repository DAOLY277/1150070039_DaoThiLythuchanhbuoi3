package com.example.daothily;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private DatabaseHandler db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // dùng field, KHÔNG tạo biến cục bộ
        db = new DatabaseHandler(this);

        // (tuỳ chọn) reset dữ liệu
        db.getWritableDatabase().delete(DatabaseHandler.TABLE_CONTACTS, null, null);

        // thêm mẫu
        db.addContact(new Contact("Ravi", "9100000000"));
        db.addContact(new Contact("Srinivas", "9199999999"));
        db.addContact(new Contact("Ngân", "9522222222"));
        db.addContact(new Contact("Bình", "9533333333"));

        // lấy dữ liệu & hiển thị: ID • Tên \n Số
        List<Contact> contacts = db.getAllContacts();
        List<String> rows = new ArrayList<>();
        for (Contact c : contacts) {
            rows.add("ID: " + c.getId() + " • " + c.getName() + "\n" + c.getPhoneNumber());
        }

        // Đảm bảo id ListView trùng với layout của bạn (lv_user hoặc lv_contacts)
        ListView lv = findViewById(R.id.lv_user);
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows);
        lv.setAdapter(adapter);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
    }
}