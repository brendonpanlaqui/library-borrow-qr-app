package com.example.egnosis;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

public class BookDescription extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_description);
        TextView bookTitleTextView = findViewById(R.id.book_title);
        TextView bookAuthorTextView = findViewById(R.id.book_author);
        TextView bookStatusTextView = findViewById(R.id.book_status);
        TextView bookDescriptionTextView = findViewById(R.id.book_description);
        ImageView bookImageView = findViewById(R.id.book_cover);
        Button borrowButton = findViewById(R.id.borrow_button);

        Intent intent = getIntent();
        Book selectedBook = intent.getParcelableExtra("SelectedBook");

        assert selectedBook != null;
        String book_title = selectedBook.getTitle();
        String book_status = selectedBook.getStatus();
        String book_author = selectedBook.getAuthor();
        String book_description = selectedBook.getDescription();
        String imageURL = selectedBook.getCover();
        String bookId = selectedBook.getBookId();

        bookTitleTextView.setText(book_title != null ? book_title : "");
        bookAuthorTextView.setText(book_author != null ? book_author : "");
        bookStatusTextView.setText(book_status != null ? book_status : "");
        bookDescriptionTextView.setText(book_description != null ? book_description : "");

        //check if image URL is valid
        if (imageURL != null && !imageURL.isEmpty()) {
            //load the book cover, display a placeholder while loading, and set the image
            Glide.with(this)
                    .load(imageURL)
                    .placeholder(R.drawable.load)
                    .into(bookImageView);
        } else {
            //if invalid, set default placeholder image
            bookImageView.setImageResource(R.drawable.load);
        }

        borrowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(BookDescription.this, SetReservationActivity.class);
                intent.putExtra("bookId", bookId);
                startActivity(intent);
            }
        });

    }
}