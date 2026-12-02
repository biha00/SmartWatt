package com.example.smartwatt;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listView;
    private TextView tvEmpty;
    private DataHelper dataHelper;
    private BottomNavigationView bottomNavigation;

    private ArrayList<HistoryItem> historyItems;
    private HistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dataHelper = new DataHelper(this);

        listView = findViewById(R.id.listViewHistory);
        tvEmpty = findViewById(R.id.tvEmpty);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        historyItems = new ArrayList<>();
        adapter = new HistoryAdapter();

        listView.setAdapter(adapter);
        listView.setEmptyView(tvEmpty);

        // open bill details
        listView.setOnItemClickListener((parent, view, position, id) -> {
            HistoryItem item = historyItems.get(position);
            if (item.isHeader) {
                return;
            }
            Intent intent = new Intent(
                    HistoryActivity.this,
                    DetailActivity.class
            );
            intent.putExtra("id", item.billId);
            startActivity(intent);
        });

        // navigation
        bottomNavigation.setSelectedItemId(R.id.nav_history);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_calculator) {

                startActivity(new Intent(
                        this, MainActivity.class
                ));
                return true;
            }
            else if (itemId == R.id.nav_history) {
                return true;
            }
            else if (itemId == R.id.nav_about) {
                startActivity(new Intent( this, AboutActivity.class
                ));
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        bottomNavigation.setSelectedItemId(R.id.nav_history);
        refreshList();
    }

    // load bills and group them by month
    private void refreshList() {
        historyItems.clear();
        Cursor cursor = dataHelper.getAllBills();
        if (cursor != null) {
            String[] months =
                    getResources().getStringArray(R.array.months);
            for (String month : months) {
                boolean headerAdded = false;
                if (cursor.moveToFirst()) {
                    do {
                        String billMonth = cursor.getString(
                                cursor.getColumnIndexOrThrow("month")
                        );

                        if (month.equalsIgnoreCase(billMonth)) {
                            int billId = cursor.getInt(
                                    cursor.getColumnIndexOrThrow("id")
                            );
                            double finalCost = cursor.getDouble(
                                    cursor.getColumnIndexOrThrow("finalcost")
                            );

                            if (!headerAdded) { //add month
                                historyItems.add(
                                        new HistoryItem(
                                                true,
                                                month,
                                                0,
                                                -1
                                        )
                                );
                                headerAdded = true;
                            }

                            // add bill record
                            historyItems.add(
                                    new HistoryItem(
                                            false,
                                            month,
                                            finalCost,
                                            billId
                                    )
                            );
                        }

                    } while (cursor.moveToNext());
                }
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }

    private static class HistoryItem {

        boolean isHeader;
        String month;
        double finalCost;
        int billId;

        HistoryItem(boolean isHeader, String month,
                    double finalCost, int billId) {

            this.isHeader = isHeader;
            this.month = month;
            this.finalCost = finalCost;
            this.billId = billId;
        }
    }


    private class HistoryAdapter extends BaseAdapter {

        private static final int TYPE_HEADER = 0;
        private static final int TYPE_BILL = 1;

        @Override
        public int getCount() {
            return historyItems.size();
        }

        @Override
        public Object getItem(int position) {
            return historyItems.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public int getViewTypeCount() {
            return 2;
        }

        @Override
        public int getItemViewType(int position) {

            return historyItems.get(position).isHeader
                    ? TYPE_HEADER : TYPE_BILL;
        }

        @Override
        public View getView(int position, View convertView,
                            ViewGroup parent) {

            HistoryItem item = historyItems.get(position);

            if (convertView == null) {

                convertView = LayoutInflater.from(
                        HistoryActivity.this
                ).inflate(
                        R.layout.list_history,
                        parent,
                        false
                );
            }

            TextView tvMonthHeader = convertView.findViewById(R.id.tvMonthHeader);
            TextView tvFinalCost =  convertView.findViewById(R.id.tvFinalCost);
            View cardBill = convertView.findViewById(R.id.cardBill);

            if (item.isHeader) {
                tvMonthHeader.setVisibility(View.VISIBLE);
                tvMonthHeader.setText(
                        item.month.toUpperCase(Locale.getDefault())
                );
                cardBill.setVisibility(View.GONE);

            }
            else {
                tvMonthHeader.setVisibility(View.GONE);
                cardBill.setVisibility(View.VISIBLE);
                tvFinalCost.setText(
                        String.format(
                                Locale.getDefault(),
                                "RM %.2f",
                                item.finalCost
                        )
                );
            }
            return convertView;
        }
    }
}
