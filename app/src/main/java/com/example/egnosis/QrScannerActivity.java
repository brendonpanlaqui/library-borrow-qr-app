package com.example.egnosis;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;
import android.content.pm.PackageManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import androidx.camera.view.PreviewView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QrScannerActivity extends AppCompatActivity {
    private static final int REQUEST_CAMERA_PERMISSION = 200;
    private PreviewView previewView;
    private ExecutorService cameraExecutor;

    private BarcodeScanner barcodeScanner;
    private boolean isQRCodeScanned = false;
    private String linkQR;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        Intent intent = getIntent();
        if (intent != null) {
            linkQR = intent.getStringExtra("linkQR");
        }

        previewView = findViewById(R.id.previewView);
        cameraExecutor = Executors.newSingleThreadExecutor();

        barcodeScanner = BarcodeScanning.getClient(); // Initialize barcode scanner

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA_PERMISSION);
        }
    }

    @OptIn(markerClass = ExperimentalGetImage.class)
    private void startCamera() {
        // Get camera provider and bind camera use cases to lifecycle
        Log.d("QrScanner", "Starting Camera");
        ProcessCameraProvider.getInstance(this).addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = ProcessCameraProvider.getInstance(this).get();
                Preview preview = new Preview.Builder().build();
                CameraSelector cameraSelector = new CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build();

                preview.setSurfaceProvider(previewView.getSurfaceProvider());

                // Image analysis use case
                ImageAnalysis imageAnalysis = new ImageAnalysis.Builder().build();
                imageAnalysis.setAnalyzer(cameraExecutor, this::processImageProxy);

                // Bind to lifecycle
                Camera camera = cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);

            } catch (Exception e) {
                Log.e("QrScanner", "Error starting camera", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @ExperimentalGetImage
    private void processImageProxy(ImageProxy imageProxy) {
        Log.d("QrScanner", "Processing Image Frame");

        InputImage image = null;
        if (imageProxy.getImage() != null) {
            image = InputImage.fromMediaImage(imageProxy.getImage(), imageProxy.getImageInfo().getRotationDegrees());
        }

        if (image != null) {
            barcodeScanner.process(image).addOnSuccessListener(barcodes -> {
                        for (Barcode barcode : barcodes) {
                            String value = barcode.getRawValue();
                            if (value != null) {
                                Log.d("QrScanner", "QR Code Value: " + value);
                                // Handle the QR code value
                                if(!isQRCodeScanned) {
                                    isQRCodeScanned = true;
                                    if (value.contains("https://console.firebase.google.com")) {
                                        if (value.equals(linkQR)) {
                                            String documentId = extractDocumentIdFromURL(value);
                                            if (documentId != null) {
                                                updateBookStatus(documentId);
                                            }
                                            Intent intent = new Intent(QrScannerActivity.this, MainActivity.class);
                                            intent.putExtra("bookshelfFragment", "BookshelfFragment");
                                            startActivity(intent);
                                        } else {
                                            Toast.makeText(QrScannerActivity.this, "This QR code does not match the selected book. ", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        Toast.makeText(QrScannerActivity.this, "Incorrect link. You will be reported to the guidance office.", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e("QrScanner", "Barcode scanning failed", e);
                    })
                    .addOnCompleteListener(task -> {
                        Log.d("QrScanner", "Image processing completed");
                        imageProxy.close();
                    });
        } else {
            Log.d("QrScanner", "Image is null, closing proxy");
            imageProxy.close();
        }
    }

    private String extractDocumentIdFromURL(String url) {
        if (url != null && url.contains("data/")) {
            int startIndex = url.indexOf("~2Fbooks~2F") + "~2Fbooks~2F".length();
            return url.substring(startIndex);
        }
        return null;
    }
    private void updateBookStatus(String documentId) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        DocumentReference bookRef = db.collection("books").document(documentId);

        //get current status of the book
        bookRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    String currentStatus = document.getString("status");
                    String borrowedBy = document.getString("borrowedBy");

                    //if the book is already borrowed by the current user
                    if ("Borrowed".equals(currentStatus)  &&  FirebaseAuth.getInstance().getCurrentUser().getUid().equals(borrowedBy)) {
                        //check for reservations
                        db.collection("books")
                                .document(documentId)
                                .collection("reservations")
                                .orderBy("reservationDate")
                                .limit(1)
                                .get()
                                .addOnSuccessListener(reservationQuery -> {
                                    if (!reservationQuery.isEmpty()) {
                                        //if there is a reservation, update status to reserved
                                        bookRef.update("status", "Reserved", "borrowedBy", null)
                                                .addOnSuccessListener(aVoid -> {
                                                    Toast.makeText(QrScannerActivity.this, "Book returned and reserved for the next user.", Toast.LENGTH_SHORT).show();
                                                })
                                                .addOnFailureListener(e -> {
                                                    Toast.makeText(QrScannerActivity.this, "Failed to reserve the book for the next user.", Toast.LENGTH_SHORT).show();
                                                });
                                    } else {
                                        //if no reservations, update status to available
                                        bookRef.update("status", "Available", "borrowedBy", null)
                                                .addOnSuccessListener(aVoid -> {
                                                    Toast.makeText(QrScannerActivity.this, "Book returned successfully!", Toast.LENGTH_SHORT).show();
                                                })
                                                .addOnFailureListener(e -> {
                                                    Toast.makeText(QrScannerActivity.this, "Failed to return the book.", Toast.LENGTH_SHORT).show();
                                                });
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(QrScannerActivity.this, "Error checking reservations.", Toast.LENGTH_SHORT).show();
                                });
                    //if book is reserved, check if the user can borrow it
                    } else if ("Reserved".equals(currentStatus)) {
                        // check how many books the user has already borrowed
                        db.collection("books")
                                .whereEqualTo("borrowedBy", FirebaseAuth.getInstance().getCurrentUser().getUid())
                                .get()
                                .addOnCompleteListener(countTask -> {
                                    if (countTask.isSuccessful()) {
                                        int borrowedCount = countTask.getResult().size();
                                        //allowed only up to 3 books
                                        if (borrowedCount < 3) {
                                            //check if user has a reservation
                                            db.collection("books")
                                                    .document(documentId)
                                                    .collection("reservations")
                                                    .whereEqualTo("reservedBy", FirebaseAuth.getInstance().getCurrentUser().getUid())
                                                    .get()
                                                    .addOnCompleteListener(reservationTask -> {
                                                        if (reservationTask.isSuccessful() && !reservationTask.getResult().isEmpty()) {
                                                            for (QueryDocumentSnapshot reservation : reservationTask.getResult()) {
                                                                String reservationDate = reservation.getString("reservationDate");
                                                                String reservationEndDate = reservation.getString("reservationEndDate");

                                                                //check if reservation is valid
                                                                if (isReservationValid(reservationDate, reservationEndDate)) {
                                                                    //delete reservation and mark the book as borrowed when expired
                                                                    db.collection("books")
                                                                            .document(documentId)
                                                                            .collection("reservations")
                                                                            .document(reservation.getId())
                                                                            .delete()
                                                                            .addOnSuccessListener(aVoid -> {
                                                                                bookRef.update("status", "Borrowed", "borrowedBy", FirebaseAuth.getInstance().getCurrentUser().getUid())
                                                                                        .addOnSuccessListener(aVoid1 -> {
                                                                                            Toast.makeText(QrScannerActivity.this, "Book borrowed successfully!", Toast.LENGTH_SHORT).show();
                                                                                        })
                                                                                        .addOnFailureListener(e -> {
                                                                                            Toast.makeText(QrScannerActivity.this, "Failed to borrow the book.", Toast.LENGTH_SHORT).show();
                                                                                        });
                                                                            })
                                                                            .addOnFailureListener(e -> {
                                                                                Toast.makeText(QrScannerActivity.this, "Failed to delete reservation.", Toast.LENGTH_SHORT).show();
                                                                            });
                                                                } else {
                                                                    Toast.makeText(QrScannerActivity.this, "Must borrow this book within reservation period.", Toast.LENGTH_SHORT).show();
                                                                }
                                                            }
                                                        }
                                                    });
                                        } else {
                                            //reach borrowing limit
                                            Toast.makeText(QrScannerActivity.this, "You can only borrow up to 3 books at a time.", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        Toast.makeText(QrScannerActivity.this, "Failed to count borrowed books.", Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        //book is currently borrowed by another user
                        Toast.makeText(QrScannerActivity.this, "Wait for the book to be returned to process your reservation", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(QrScannerActivity.this, "Book not found.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private boolean isReservationValid(String reservationDate, String reservationEndDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String currentDate = sdf.format(new Date());

        return currentDate.compareTo(reservationDate) >= 0 && currentDate.compareTo(reservationEndDate) <= 0;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cameraExecutor.shutdown();
    }
}
