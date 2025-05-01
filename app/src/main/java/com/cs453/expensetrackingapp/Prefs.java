package com.cs453.expensetrackingapp;

import static android.content.Context.MODE_PRIVATE;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Prefs {
    private static final String KEY_MAP = "expense_map";

    public static void saveExpenseMap(Context ctx, Map<Category, List<Expense>> map) {
        JSONArray mapArray = new JSONArray();
        try {
            for (Map.Entry<Category,List<Expense>> e : map.entrySet()) {
                JSONObject catObj = new JSONObject();
                catObj.put("category", e.getKey().toString());
                JSONArray exArr = new JSONArray();
                for (Expense ex : e.getValue()) {
                    JSONObject o = new JSONObject();
                    o.put("name",   ex.getExpenseName());
                    o.put("date",   ex.getExpenseDate().toString());
                    o.put("cost",   ex.getCost());
                    o.put("reason", ex.getReason());
                    o.put("notes",  ex.getNotes());
                    exArr.put(o);
                }
                catObj.put("expenses", exArr);
                mapArray.put(catObj);
            }
            ctx.getSharedPreferences("prefs", MODE_PRIVATE)
                    .edit()
                    .putString(KEY_MAP, mapArray.toString())
                    .apply();
        } catch (JSONException x) {
            Log.e("Prefs", "couldn't build JSON", x);
        }
    }

    public static Map<Category,List<Expense>> loadExpenseMap(Context ctx) {
        String raw = ctx.getSharedPreferences("prefs", MODE_PRIVATE)
                .getString(KEY_MAP, null);
        Map<Category,List<Expense>> map = new HashMap<>();
        if (raw == null) return map;
        try {
            JSONArray mapArray = new JSONArray(raw);
            for (int i = 0; i < mapArray.length(); i++) {
                JSONObject catObj = mapArray.getJSONObject(i);
                Category cat = Category.valueOf(catObj.getString("category"));
                JSONArray exArr = catObj.getJSONArray("expenses");
                List<Expense> list = new ArrayList<>();
                for (int j = 0; j < exArr.length(); j++) {
                    JSONObject o = exArr.getJSONObject(j);
                    Expense e = new Expense(
                            LocalDate.parse(o.getString("date")),
                            o.getString("name"),
                            cat,
                            new BigDecimal(o.getDouble("cost")),
                            o.getString("reason"),
                            o.getString("notes")
                    );
                    list.add(e);
                }
                map.put(cat, list);
            }
        } catch (JSONException x) {
            Log.e("Prefs", "couldn't parse JSON", x);
        }
        return map;
    }
}
