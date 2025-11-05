package com.example.egnosis;

import android.animation.Animator;
import android.animation.AnimatorInflater;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {
    private final Context context;
    private final List<Book> books, filteredBooks;

    public BookAdapter(Context context, List<Book> books) {
        this.context = context;  // Directly use context passed from the CatalogFragment
        this.books = books;
        this.filteredBooks = new ArrayList<>(books);
    }


    public class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView bookCover;
        TextView bookTitle, bookAuthor;
        CardView cardView;
        Animator increase, decrease;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            bookCover = itemView.findViewById(R.id.book_cover);
            bookTitle = itemView.findViewById(R.id.book_information);
            bookAuthor= itemView.findViewById(R.id.book_information_author);

            cardView = itemView.findViewById(R.id.card_view);
            increase = AnimatorInflater.loadAnimator(context, R.animator.elevation_increase);
            decrease = AnimatorInflater.loadAnimator(context, R.animator.elevation_decrease);


            // Set onClickListener with context from adapter
            cardView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    increase.setTarget(cardView);
                    increase.start();
                    increase.addListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            decrease.setTarget(cardView);
                            decrease.start();
                        }
                    });
                    int selectedPosition = getBindingAdapterPosition();

                    if (selectedPosition != RecyclerView.NO_POSITION){
                        Book selectedBook = books.get(selectedPosition);
                        Intent intent = new Intent(context, BookDescription.class);
                        intent.putExtra("SelectedBook", selectedBook);
                        context.startActivity(intent);
                    }
                }
            });
        }
    }


    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the item view using the context
        View view = LayoutInflater.from(context).inflate(R.layout.item_view, parent, false);
        return new BookViewHolder(view); // Pass the inflated view to the ViewHolder
    }


    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        if (filteredBooks.isEmpty() || position >= filteredBooks.size()) {
            return; // Prevent crashes from invalid positions
        }

        // Get the book from filteredBooks
        Book book = filteredBooks.get(position);

        // Set the title
        holder.bookTitle.setText(book.getTitle() != null ? book.getTitle() : "Unknown Title");
        holder.bookAuthor.setText(book.getAuthor() != null ? book.getAuthor() : "Unknown Author");

        String imageURL = book.getCover();

        //check if image URL is valid
        if (imageURL != null && !imageURL.isEmpty()) {
            //load the book cover, display a placeholder while loading, and set the image
            Glide.with(context)
                    .load(imageURL)
                    .placeholder(R.drawable.load)
                    .into(holder.bookCover);
        }  else {
            //if invalid, set default placeholder image
            holder.bookCover.setImageResource(R.drawable.load); // default image
        }
    }

    @Override
    public int getItemCount() {
        return filteredBooks.size();  // Return the size of the books list
    }
    public void filter(String query) {
        filteredBooks.clear();
        if (query.isEmpty()) {
            filteredBooks.addAll(books);
        } else {
            for (Book item : books) {
                if (item.getTitle().toLowerCase().contains(query.toLowerCase())) {
                    filteredBooks.add(item);
                }
                else if(item.getAuthor().toLowerCase().contains(query.toLowerCase())){
                    filteredBooks.add(item);
                }
                else if(item.getStatus().toLowerCase().contains(query.toLowerCase())){
                    filteredBooks.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

}
