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
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ShelfAdapter extends RecyclerView.Adapter<ShelfAdapter.BookViewHolder> {
    private final Context context;
    private final List<Book> books;
    private final List<Book> filteredBooks;

    public ShelfAdapter(Context context, List<Book> books) {
        this.context = context;  // Directly use context passed from the CatalogFragment
        this.books = books;
        this.filteredBooks = new ArrayList<>(books);

    }


    public class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView bookCover;
        TextView bookTitle;
        TextView bookAuthor;
        CardView cardView;
        Animator increase;
        Animator decrease;


        public BookViewHolder(@NonNull View itemView) {
            super(itemView);
            bookCover = itemView.findViewById(R.id.borrowed_book_cover);
            bookTitle = itemView.findViewById(R.id.borrowed_book_information);
            bookAuthor= itemView.findViewById(R.id.borrowed_book_information_author);

            cardView = itemView.findViewById(R.id.borrowed_card_view);
            increase= AnimatorInflater.loadAnimator(context, R.animator.elevation_increase);
            decrease= AnimatorInflater.loadAnimator(context, R.animator.elevation_decrease);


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
                        Book selectedBook= books.get(selectedPosition);
                        Intent intent = new Intent(context, ReturnDescriptionActivity.class);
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
        View view = LayoutInflater.from(context).inflate(R.layout.bookshelf_view, parent, false);
        return new BookViewHolder(view); // Pass the inflated view to the ViewHolder
    }


    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        if (filteredBooks.isEmpty() || position >= filteredBooks.size()) {
            return; // Prevent crashes from invalid positions
        }

        // get the book from filteredBooks
        Book book = filteredBooks.get(position);

        // set the title
        holder.bookTitle.setText(book.getTitle());
        holder.bookAuthor.setText(book.getAuthor());

        //load book cover image
        String imageURL = book.getCover();
        if (imageURL != null && !imageURL.isEmpty()) {
            Glide.with(context)
                    .load(imageURL)
                    .placeholder(R.drawable.load)
                    .into(holder.bookCover);
        }  else {
            holder.bookCover.setImageResource(R.drawable.load); // Default image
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
