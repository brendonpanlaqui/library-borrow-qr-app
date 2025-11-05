package com.example.egnosis;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class SetReservationActivity extends AppCompatActivity {
    CalendarView calendarView;
    Button confirmButton, cancelButton;
    Calendar startDate = Calendar.getInstance();
    private Book selectedBook;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_reservation);

        String bookId = getIntent().getStringExtra("bookId");

        calendarView = findViewById(R.id.calendar_view);
        calendarView.setDateTextAppearance(R.style.MyDateTextAppearance);
        confirmButton = findViewById(R.id.confirm_button);
        cancelButton = findViewById(R.id.cancel_button);

        calendarView.setMinDate(System.currentTimeMillis());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            startDate.set(year, month, dayOfMonth);
            // Check if the selected day is Sunday
            if (startDate.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                // Move to the next day (Monday)
                startDate.add(Calendar.DAY_OF_MONTH, 1);

                // Update the CalendarView to reflect the new valid date
                calendarView.setDate(startDate.getTimeInMillis(), true, true);

                // Notify the user
                Toast.makeText(this, "Sundays are not selectable. Moving to Monday.", Toast.LENGTH_SHORT).show();
            }
            String selectedStartDate = dateFormat.format(startDate.getTime());

            //check if date is already reserved
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("books")
                    .document(bookId)
                    .collection("reservations")
                    .whereEqualTo("reservationDate", selectedStartDate)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (!querySnapshot.isEmpty()) {
                            //if already reserved
                            Toast.makeText(SetReservationActivity.this, "This book is already reserved on " + selectedStartDate + ". Please choose another date.", Toast.LENGTH_LONG).show();
                            startDate.add(Calendar.DAY_OF_MONTH, 1);

                            calendarView.setDate(startDate.getTimeInMillis(), true, true);
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(SetReservationActivity.this, "Failed to check reservation.", Toast.LENGTH_SHORT).show());
        });

        //confirm reservation click listener
        confirmButton.setOnClickListener(view -> {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            String selectedStartDate = dateFormat.format(startDate.getTime());

            Calendar endDate = (Calendar) startDate.clone(); // Clone to avoid altering startDate
            endDate.add(Calendar.DAY_OF_MONTH, 1); // Add 1 day for the end date
            // Check if the end date falls on a Sunday
            if (endDate.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                endDate.add(Calendar.DAY_OF_MONTH, 1); // Move to Monday if it's Sunday
            }

            String formattedEndDate = dateFormat.format(endDate.getTime());

            DocumentReference bookRef = db.collection("books").document(bookId);
            Map<String, Object> reservationData = new HashMap<>();
            reservationData.put("reservedBy", FirebaseAuth.getInstance().getCurrentUser().getUid());
            reservationData.put("reservationDate", selectedStartDate);
            reservationData.put("reservationEndDate", formattedEndDate);

            bookRef.collection("reservations").add(reservationData)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(SetReservationActivity.this, "Reserve until: " + formattedEndDate, Toast.LENGTH_LONG).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(SetReservationActivity.this, "Reservation failed.", Toast.LENGTH_SHORT).show();
                    });

            bookRef.update("status", "Reserved");

            Intent intent = new Intent(SetReservationActivity.this, MainActivity.class);
            intent.putExtra("bookshelfFragment", "BookshelfFragment");
            startActivity(intent);
        });
        cancelButton.setOnClickListener(view-> finish());
    }
}