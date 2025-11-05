package com.example.egnosis;


import android.os.Bundle;


import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BookshelfFragment extends Fragment {
    private RecyclerView recyclerView;
    private ShelfAdapter shelfAdapter;
    private List<Book> bookList;
    private SearchView searchView;
    private EditText searchEditText;
    private ImageView searchIcon;

    public BookshelfFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_bookshelf, container, false);

        // Initialize the RecyclerView
        recyclerView = view.findViewById(R.id.bookshelf_recycler_view);
        searchView = view.findViewById(R.id.borrowed_search_view);
        searchView.setIconifiedByDefault(false);
        searchEditText= (EditText) searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
        searchEditText.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.gray));
        searchIcon = (ImageView) searchView.findViewById(androidx.appcompat.R.id.search_mag_icon);
        searchIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.gray));

        bookList = new ArrayList<>();
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));

        //get currently borrowed or reserved by the user
        getBooks();
        getReservedBooks();

        return view;

    }
    private void getBooks() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        //filter books borrowed by the user
        db.collection("books")
                .whereEqualTo("borrowedBy", FirebaseAuth.getInstance().getCurrentUser().getUid())
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        bookList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String title = document.getString("title");
                            String cover = document.getString("cover");
                            String status = document.getString("status");
                            String author = document.getString("author");
                            String description = document.getString("description");
                            String link = document.getString("link");
                            String borrower = document.getString("borrowedBy");
                            String bookId = document.getString("bookId");

                            Book book = new Book(title, cover, status, author, description, link, borrower, bookId);
                            bookList.add(book);
                        }
                        // Check if the activity is not null
                        if (getActivity() != null) {
                            shelfAdapter = new ShelfAdapter(getContext(), bookList);
                            recyclerView.setAdapter(shelfAdapter);
                            shelfAdapter.notifyDataSetChanged();

                            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                                @Override
                                public boolean onQueryTextSubmit(String query) {
                                    shelfAdapter.filter(query); // Filter based on query
                                    return false;
                                }

                                @Override
                                public boolean onQueryTextChange(String newText) {
                                    shelfAdapter.filter(newText); // Filter as user types
                                    return false;
                                }
                            });
                        }
                    }
                });
    }

    private void getReservedBooks() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        //filter books reserved by the user
        db.collection("books")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot bookDoc : task.getResult()) {
                            String bookId = bookDoc.getId();
                            //access reservations sub collection of each book
                            db.collection("books")
                                    .document(bookId)
                                    .collection("reservations")
                                    .whereEqualTo("reservedBy", FirebaseAuth.getInstance().getCurrentUser().getUid())
                                    .get()
                                    .addOnCompleteListener(reservationTask -> {
                                        if (reservationTask.isSuccessful()) {
                                            for (QueryDocumentSnapshot reservationDoc : reservationTask.getResult()) {
                                                String title = bookDoc.getString("title");
                                                String cover = bookDoc.getString("cover");
                                                String status = bookDoc.getString("status");
                                                String author = bookDoc.getString("author");
                                                String description = bookDoc.getString("description");
                                                String link = bookDoc.getString("link");
                                                String borrower = bookDoc.getString("borrowedBy");
                                                String reservationEndDate = reservationDoc.getString("reservationEndDate");

                                                //check if the reservation has expired
                                                if (isReservationExpired(reservationEndDate)) {
                                                    db.collection("books").document(bookId)
                                                            .update("status", "Expired")
                                                            .addOnSuccessListener(aVoid -> {
                                                                Toast.makeText(getContext(), "Book status updated to expired.", Toast.LENGTH_SHORT).show();
                                                            })
                                                            .addOnFailureListener(e -> {
                                                                Toast.makeText(getContext(), "Failed to update book status.", Toast.LENGTH_SHORT).show();
                                                            });
                                                }

                                                Book book = new Book(title, cover, status, author, description, link, borrower, bookId);
                                                bookList.add(book);
                                            }

                                            // Update the adapter with the reserved books
                                            if (getActivity() != null) {
                                                shelfAdapter = new ShelfAdapter(getContext(), bookList);
                                                recyclerView.setAdapter(shelfAdapter);
                                                shelfAdapter.notifyDataSetChanged();

                                                // Setup search functionality
                                                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                                                    @Override
                                                    public boolean onQueryTextSubmit(String query) {
                                                        shelfAdapter.filter(query); // Filter based on query
                                                        return false;
                                                    }

                                                    @Override
                                                    public boolean onQueryTextChange(String newText) {
                                                        shelfAdapter.filter(newText); // Filter as user types
                                                        return false;
                                                    }
                                                });
                                            }
                                        }
                                    });
                        }
                    } else {
                        Toast.makeText(getContext(), "Failed to fetch books.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private boolean isReservationExpired(String reservationEndDate) {
        //date format to match input date string
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

        try {
            Date endDate = sdf.parse(reservationEndDate); //parse the end date
            Date currentDate = new Date();  // acquire the current date

            //checks if current date is after the reservation end date
            return currentDate.after(endDate);
        } catch (ParseException e) {
            e.printStackTrace();
            return false;  // log the error, and if there's an error parsing the date, consider it not expired
        }
    }
}