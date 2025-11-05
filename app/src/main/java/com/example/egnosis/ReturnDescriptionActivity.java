package com.example.egnosis;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class ReturnDescriptionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = getIntent();
        Book selectedBook = intent.getParcelableExtra("SelectedBook");
        assert selectedBook != null;
        String book_status = selectedBook.getStatus();
        if (book_status.equalsIgnoreCase("Reserved")){
            setContentView(R.layout.scan_view);
            TextView bookTitleTextView = findViewById(R.id.return_book_title);
            TextView bookAuthorTextView = findViewById(R.id.return_book_author);
            TextView bookStatusTextView = findViewById(R.id.return_book_status);
            TextView bookDescriptionTextView = findViewById(R.id.return_book_description);
            ImageView bookImageView = findViewById(R.id.return_book_cover);
            Button scanButton = findViewById(R.id.scan_button);
            Button terminateButton = findViewById(R.id.terminate_button);

            String book_title= selectedBook.getTitle();
            String book_author= selectedBook.getAuthor();
            String book_description= selectedBook.getDescription();
            String imageURL = selectedBook.getCover();
            String linkQR = selectedBook.getLink();

            bookTitleTextView.setText(book_title != null ? book_title : "");
            bookAuthorTextView.setText(book_author != null ? book_author : "");
            bookStatusTextView.setText(book_status != null ? book_status : "");
            bookDescriptionTextView.setText(book_description != null ? book_description : "");

            if (imageURL != null && !imageURL.isEmpty()) {
                Glide.with(this)
                        .load(imageURL)
                        .placeholder(R.drawable.load)
                        .into(bookImageView);
            } else {
                bookImageView.setImageResource(R.drawable.load);
            }

            //scan QR click listener
            scanButton.setOnClickListener(view -> {
                Intent newIntent= new Intent(ReturnDescriptionActivity.this, QrScannerActivity.class);
                newIntent.putExtra("linkQR", linkQR);
                startActivity(newIntent);
            });

            //terminate reservation click listener
            terminateButton.setOnClickListener(view -> {
                FirebaseFirestore db = FirebaseFirestore.getInstance();

                db.collection("books")
                        .document(selectedBook.getBookId())
                        .collection("reservations")
                        .whereEqualTo("reservedBy", FirebaseAuth.getInstance().getCurrentUser().getUid())
                        .get()
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                for (QueryDocumentSnapshot document : task.getResult()) {
                                    db.collection("books")
                                            .document(selectedBook.getBookId())
                                            .collection("reservations")
                                            .document(document.getId())
                                            .delete()
                                            .addOnSuccessListener(aVoid -> {
                                                db.collection("books")
                                                        .document(selectedBook.getBookId())
                                                        .update("status", "Available")
                                                        .addOnSuccessListener(aVoid1 -> {
                                                            Toast.makeText(ReturnDescriptionActivity.this, "Cancelled reservation", Toast.LENGTH_LONG).show();
                                                            Intent newIntent = new Intent(ReturnDescriptionActivity.this, MainActivity.class);
                                                            startActivity(newIntent);
                                                            finish();
                                                        })
                                                        .addOnFailureListener(e -> {
                                                            Toast.makeText(ReturnDescriptionActivity.this, "Failed to update book status.", Toast.LENGTH_SHORT).show();
                                                        });
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(ReturnDescriptionActivity.this, "Failed to terminate reservation.", Toast.LENGTH_SHORT).show();
                                            });
                                }
                            }
                        });
            });
        } else if (book_status.equalsIgnoreCase("Borrowed" ) || book_status.equalsIgnoreCase("Expired")){
            setContentView(R.layout.return_scan_view);
            TextView bookTitleTextView = findViewById(R.id.return_book_title);
            TextView bookAuthorTextView = findViewById(R.id.return_book_author);
            TextView bookStatusTextView = findViewById(R.id.return_book_status);
            TextView bookDescriptionTextView = findViewById(R.id.return_book_description);
            ImageView bookImageView = findViewById(R.id.return_book_cover);
            Button returnButton = findViewById(R.id.return_scan_button);

            String book_title = selectedBook.getTitle();
            String book_author = selectedBook.getAuthor();
            String book_description = selectedBook.getDescription();
            String imageURL = selectedBook.getCover();
            String linkQR = selectedBook.getLink();

            bookTitleTextView.setText(book_title != null ? book_title : "");
            bookAuthorTextView.setText(book_author != null ? book_author : "");
            bookStatusTextView.setText(book_status != null ? book_status : "");
            bookDescriptionTextView.setText(book_description != null ? book_description : "");

            //load book cover image
            if (imageURL != null && !imageURL.isEmpty()) {
                Glide.with(this)
                        .load(imageURL)
                        .placeholder(R.drawable.load)
                        .into(bookImageView);
            } else {
                bookImageView.setImageResource(R.drawable.load);
            }

            //return book click listener
            returnButton.setOnClickListener(view -> {
                Intent newIntent = new Intent(ReturnDescriptionActivity.this, QrScannerActivity.class);
                newIntent.putExtra("linkQR", linkQR);
                startActivity(newIntent);
            });
        }
    }
}