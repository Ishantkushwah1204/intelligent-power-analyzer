// File: src/main/java/com/poweranalyzer/firebase/FirebaseService.java
package com.poweranalyzer.firebase;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.UserRecord;
import com.google.firebase.cloud.FirestoreClient;
import com.google.cloud.firestore.Firestore;
import com.google.api.core.ApiFuture; // Added for ApiFuture
import com.google.cloud.firestore.WriteResult; // Added for WriteResult

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutionException; // Added for ExecutionException
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Service class to initialize Firebase and provide access to Firestore and FirebaseAuth.
 * It handles the loading of the service account key and basic authentication.
 */
public class FirebaseService {

    private static final Logger LOGGER = Logger.getLogger(FirebaseService.class.getName());
    // Ensure this path is correct relative to your project's execution context.
    // If running from JAR, 'src/main/resources/' content is at the root of the JAR.
    // If running from IDE, it depends on IDE's classpath setup.
    // For Maven, the pom.xml ensures resources are bundled correctly.
    // If you moved it to the project root for debugging, change this back to "src/main/resources/serviceAccountKey.json"
    // and ensure it's in src/main/resources/
    private static final String SERVICE_ACCOUNT_KEY_PATH = "src/main/resources/serviceAccountKey.json";
    private static FirebaseApp firebaseApp;
    private static Firestore firestoreDb;
    private static FirebaseAuth firebaseAuth;
    private static String currentUserId; // To store the authenticated user's ID

    /**
     * Initializes the Firebase application. This method should be called once at application startup.
     * It uses the service account key for authentication.
     */
    public static void initializeFirebase() {
        if (firebaseApp == null) {
            try {
                InputStream serviceAccount = new FileInputStream(SERVICE_ACCOUNT_KEY_PATH);

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        // .setDatabaseUrl("https://<YOUR_PROJECT_ID>.firebaseio.com") // Optional: if using Realtime Database
                        .build();

                firebaseApp = FirebaseApp.initializeApp(options);
                firestoreDb = FirestoreClient.getFirestore(firebaseApp);
                firebaseAuth = FirebaseAuth.getInstance(firebaseApp);
                LOGGER.info("Firebase initialized successfully.");

                // Attempt to sign in anonymously or get current user
                signInAnonymously();

            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Error initializing Firebase: Service account key file not found or invalid. Make sure " + SERVICE_ACCOUNT_KEY_PATH + " exists and is valid.", e);
                System.err.println("Firebase initialization failed. Please ensure 'serviceAccountKey.json' is correctly placed and configured.");
                System.exit(1); // Exit if Firebase cannot be initialized
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Unexpected error during Firebase initialization.", e);
                System.err.println("An unexpected error occurred during Firebase initialization: " + e.getMessage());
                System.exit(1);
            }
        }
    }

    /**
     * Attempts to sign in anonymously. If a user is already signed in, it will use that user.
     * This is a simple way to get a user ID for Firestore operations without a login UI.
     * It now checks if the user exists before attempting to create.
     */
    private static void signInAnonymously() {
        final String ANONYMOUS_USER_UID = "power_analyzer_user"; // Fixed UID for simplicity

        try {
            // Try to get the user first
            UserRecord userRecord = firebaseAuth.getUser(ANONYMOUS_USER_UID);
            currentUserId = userRecord.getUid();
            LOGGER.info("Firebase user '" + ANONYMOUS_USER_UID + "' already exists. Using existing UID.");

        } catch (FirebaseAuthException e) {
            if (e.getErrorCode().equals("auth/user-not-found")) {
                // User does not exist, so create it
                try {
                    UserRecord newUserRecord = firebaseAuth.createUser(new UserRecord.CreateRequest().setUid(ANONYMOUS_USER_UID));
                    currentUserId = newUserRecord.getUid();
                    LOGGER.info("Firebase user '" + ANONYMOUS_USER_UID + "' created successfully.");
                } catch (FirebaseAuthException createEx) {
                    LOGGER.log(Level.SEVERE, "Error creating Firebase user: " + createEx.getMessage(), createEx);
                    System.err.println("Failed to create Firebase user: " + createEx.getMessage());
                }
            } else {
                // Other FirebaseAuthException (e.g., permissions, invalid ID)
                LOGGER.log(Level.SEVERE, "Error getting Firebase user: " + e.getMessage(), e);
                System.err.println("Failed to get authenticated user ID for Firebase operations: " + e.getMessage());
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Unexpected error during Firebase authentication setup.", e);
            System.err.println("An unexpected error occurred during Firebase authentication setup: " + e.getMessage());
        }

        if (currentUserId == null) {
            // If currentUserId is still null after attempts, it means authentication failed.
            LOGGER.log(Level.SEVERE, "Authentication failed. currentUserId is null.");
            System.err.println("Authentication failed. Cannot proceed with Firebase operations.");
        }
    }


    /**
     * Gets the initialized Firestore database instance.
     * @return The Firestore instance.
     * @throws IllegalStateException if Firebase has not been initialized.
     */
    public static Firestore getFirestoreDb() {
        if (firestoreDb == null) {
            throw new IllegalStateException("Firebase has not been initialized. Call initializeFirebase() first.");
        }
        return firestoreDb;
    }

    /**
     * Gets the initialized FirebaseAuth instance.
     * @return The FirebaseAuth instance.
     * @throws IllegalStateException if Firebase has not been initialized.
     */
    public static FirebaseAuth getFirebaseAuth() {
        if (firebaseAuth == null) {
            throw new IllegalStateException("Firebase has not been initialized. Call initializeFirebase() first.");
        }
        return firebaseAuth;
    }

    /**
     * Gets the UID of the current authenticated user.
     * @return The current user's UID.
     * @throws IllegalStateException if Firebase has not been initialized or user not authenticated.
     */
    public static String getCurrentUserId() {
        if (currentUserId == null) {
            throw new IllegalStateException("User not authenticated. Ensure Firebase is initialized and signInAnonymously() was successful.");
        }
        return currentUserId;
    }

    /**
     * Deletes an appliance document from Firestore.
     *
     * @param applianceId The ID of the appliance document to delete.
     * @return true if deletion was successful, false otherwise.
     */
    public static boolean deleteAppliance(String applianceId) {
        try {
            String userId = getCurrentUserId();
            ApiFuture<WriteResult> deleteResult = getFirestoreDb()
                    .collection("users")
                    .document(userId)
                    .collection("appliances")
                    .document(applianceId)
                    .delete();
            deleteResult.get(); // Blocks until deletion is complete
            LOGGER.info("Appliance with ID '" + applianceId + "' deleted successfully from Firebase.");
            return true;
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Firebase not initialized or user not authenticated when trying to delete appliance.", e);
            System.err.println("Firebase not ready. Cannot delete appliance.");
            return false;
        } catch (ExecutionException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Error deleting appliance with ID '" + applianceId + "' from Firebase: " + e.getMessage(), e);
            System.err.println("Error deleting appliance from cloud: " + e.getMessage());
            // Restore interrupted status
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }
}
