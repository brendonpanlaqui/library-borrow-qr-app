package com.example.egnosis;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.NonNull;

public class Book implements Parcelable {
    private String title, cover, status, description, author, link, borrower, bookId;

    public Book(String title, String cover, String status, String author, String description, String link, String borrower, String bookId) {
        this.title = title;
        this.cover = cover;
        this.status= status;
        this.description= description;
        this.author = author;
        this.link = link;
        this.borrower = borrower;
        this.bookId = bookId;
    }

    protected Book(Parcel in) {
        title = in.readString();
        cover = in.readString();
        status = in.readString();
        description = in.readString();
        author = in.readString();
        link = in.readString();
        borrower = in.readString();
        bookId = in.readString();
    }

    public static final Creator<Book> CREATOR = new Creator<Book>() {
        @Override
        public Book createFromParcel(Parcel in) {
            return new Book(in);
        }

        @Override
        public Book[] newArray(int size) {
            return new Book[size];
        }
    };

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCover() {
        return cover;
    }

    public void setCover(String cover) {
        this.cover = cover;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getBorrower() {
        return borrower;
    }

    public void setBorrower(String borrower) {
        this.borrower = borrower;
    }

    public String getBookId() {
        return bookId;
    }

    public void setBookId(String bookId) {
        this.bookId = bookId;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(@NonNull Parcel parcel, int i) {
        parcel.writeString(title);
        parcel.writeString(cover);
        parcel.writeString(status);
        parcel.writeString(description);
        parcel.writeString(author);
        parcel.writeString(link);
        parcel.writeString(borrower);
        parcel.writeString(bookId);
    }
}