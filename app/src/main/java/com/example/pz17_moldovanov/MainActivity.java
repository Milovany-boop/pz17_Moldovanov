package com.example.pz17_moldovanov; // замените на ваш пакет

import androidx.appcompat.app.AppCompatActivity;
import android.annotation.SuppressLint;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String LOG_TAG = "myLogs";
    private EditText etName, etEmail;
    private TextView tvResult;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        tvResult = findViewById(R.id.tvResult);
        Button btnAdd = findViewById(R.id.btnAdd);
        Button btnRead = findViewById(R.id.btnRead);
        Button btnClear = findViewById(R.id.btnClear);

        btnAdd.setOnClickListener(this);
        btnRead.setOnClickListener(this);
        btnClear.setOnClickListener(this);

        dbHelper = new DBHelper(this);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onClick(View v) {
        String name = etName.getText().toString();
        String email = etEmail.getText().toString();
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();

        int id = v.getId();
        if (id == R.id.btnAdd) {
            Log.d(LOG_TAG, "Добавление записи");
            cv.put(DBHelper.COLUMN_NAME, name);
            cv.put(DBHelper.COLUMN_EMAIL, email);
            long rowID = db.insert(DBHelper.TABLE_NAME, null, cv);
            Log.d(LOG_TAG, "строка вставлена, ID = " + rowID);
            tvResult.setText("Добавлена запись с ID = " + rowID);
        } else if (id == R.id.btnRead) {
            Log.d(LOG_TAG, "Чтение всех записей");
            Cursor c = db.query(DBHelper.TABLE_NAME, null, null, null, null, null, null);
            StringBuilder sb = new StringBuilder();
            if (c.moveToFirst()) {
                int idCol = c.getColumnIndex(DBHelper.COLUMN_ID);
                int nameCol = c.getColumnIndex(DBHelper.COLUMN_NAME);
                int emailCol = c.getColumnIndex(DBHelper.COLUMN_EMAIL);
                do {
                    int recordId = c.getInt(idCol);
                    String recordName = c.getString(nameCol);
                    String recordEmail = c.getString(emailCol);
                    Log.d(LOG_TAG, "ID = " + recordId + ", name = " + recordName + ", email = " + recordEmail);
                    sb.append("ID = ").append(recordId)
                            .append(", name = ").append(recordName)
                            .append(", email = ").append(recordEmail)
                            .append("\n");
                } while (c.moveToNext());
            } else {
                Log.d(LOG_TAG, "0 rows");
                sb.append("Нет записей");
            }
            c.close();
            tvResult.setText(sb.toString());
        } else if (id == R.id.btnClear) {
            Log.d(LOG_TAG, "Очистка таблицы");
            int deleted = db.delete(DBHelper.TABLE_NAME, null, null);
            Log.d(LOG_TAG, "удалено строк: " + deleted);
            tvResult.setText("Удалено строк: " + deleted);
        }
        dbHelper.close();
    }
}