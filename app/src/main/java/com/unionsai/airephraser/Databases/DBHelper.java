package com.unionsai.airephraser.Databases;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.unionsai.airephraser.Models.ChattingModel;

import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    public static String dbName = "AI Rephrase";
    public static int dbVersion = 1;
    public String tableName = "shan";

    public DBHelper(@Nullable Context context) {
        super(context, dbName, null, dbVersion);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL("create table " + tableName + "" +
                "(id integer primary key autoincrement," +
                "userInput text," +
                "aiResponse text)"
        );

    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL("DROP table if exists " + tableName);
        onCreate(sqLiteDatabase);
    }

    public boolean inserValues(String userInput, String aiResponse) {
        SQLiteDatabase database = getReadableDatabase();
        ContentValues values = new ContentValues();
        values.put("userInput", userInput);
        values.put("aiResponse", aiResponse);

        long id = database.insert(tableName, null, values);
        if (id <= 0) {
            return false;
        } else {
            return true;
        }
    }

    public ArrayList<ChattingModel> getList() {
        ArrayList<ChattingModel> arrayList = new ArrayList<>();
        SQLiteDatabase database = this.getWritableDatabase();

        Cursor cursor = database.rawQuery("SELECT * FROM " + tableName, null);
        if (cursor.moveToFirst()) {
            do {
                ChattingModel model = new ChattingModel();
                model.setChattingNumber(cursor.getInt(0)+"");
                model.setUserInputQstnText(cursor.getString(1));
                model.setAiResponseText(cursor.getString(2));
                arrayList.add(model);
            } while (cursor.moveToNext());
        }
        Log.d("Array Size", arrayList.size() + "");
        cursor.close();
        database.close();
        return arrayList;
    }

    public int deleteChat(String id){
        SQLiteDatabase database = this.getWritableDatabase();
        return database.delete(tableName, "id="+id, null);
    }
}
