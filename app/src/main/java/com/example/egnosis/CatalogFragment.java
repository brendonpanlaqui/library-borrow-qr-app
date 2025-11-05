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

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CatalogFragment extends Fragment {
    private RecyclerView recyclerView;
    private BookAdapter bookAdapter;
    private List<Book> bookList;
    private SearchView searchView;
    private EditText searchEditText;
    ImageView searchIcon;

    public CatalogFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_catalog, container, false);

        // Initialize the RecyclerView
        recyclerView = view.findViewById(R.id.recycler_view);
        searchView = view.findViewById(R.id.search_view);
        searchView.setIconifiedByDefault(false);
        searchEditText = (EditText) searchView.findViewById(androidx.appcompat.R.id.search_src_text);
        searchEditText.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
        searchEditText.setHintTextColor(ContextCompat.getColor(requireContext(), R.color.gray));
        searchIcon = (ImageView) searchView.findViewById(androidx.appcompat.R.id.search_mag_icon);
        searchIcon.setColorFilter(ContextCompat.getColor(requireContext(), R.color.gray));

        bookList = new ArrayList<>();
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));

        getBooks();

        return view; // Ensure the view is returned here
    }

    private void getBooks() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        //get all books available or reserved
        db.collection("books")
                .whereIn("status", Arrays.asList("Available", "Reserved"))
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
                            bookAdapter = new BookAdapter(getContext(), bookList);
                            recyclerView.setAdapter(bookAdapter);
                            bookAdapter.notifyDataSetChanged();

                            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                                @Override
                                public boolean onQueryTextSubmit(String query) {
                                    bookAdapter.filter(query); // Filter based on query
                                    return false;
                                }

                                @Override
                                public boolean onQueryTextChange(String newText) {
                                    bookAdapter.filter(newText); // Filter as user types
                                    return false;
                                }
                            });
                        }
                    }
                });
    }
}