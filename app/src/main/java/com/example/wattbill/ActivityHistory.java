package com.example.wattbill;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ActivityHistory extends AppCompatActivity {

    private ListView listViewBills;
    private DatabaseHelper dbHelper;
    private List<BillRecord> billList = new ArrayList<>();
    private BillListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setTitle("WattBill - Saved Bills");

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);

        adapter = new BillListAdapter();
        listViewBills.setAdapter(adapter);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord selected = billList.get(position);
            Intent intent = new Intent(ActivityHistory.this, ActivityDetail.class);
            intent.putExtra("BILL_ID", selected.getId());
            startActivity(intent);
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billList = dbHelper.getAllBills();
        adapter.notifyDataSetChanged();
        if (billList.isEmpty()) {
            Toast.makeText(this, "No saved bill records found", Toast.LENGTH_SHORT).show();
        }
    }

    private class BillListAdapter extends ArrayAdapter<BillRecord> {
        BillListAdapter() {
            super(ActivityHistory.this, R.layout.row_bill_item, billList);
        }

        @Override
        public int getCount() {
            return billList.size();
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_bill_item, parent, false);
            }
            TextView tvMonth = convertView.findViewById(R.id.tvRowMonth);
            TextView tvFinalCost = convertView.findViewById(R.id.tvRowFinalCost);

            BillRecord item = billList.get(position);
            tvMonth.setText(item.getMonth());
            tvFinalCost.setText(String.format(Locale.getDefault(), "RM %.2f", item.getFinalCost()));
            return convertView;
        }
    }
}