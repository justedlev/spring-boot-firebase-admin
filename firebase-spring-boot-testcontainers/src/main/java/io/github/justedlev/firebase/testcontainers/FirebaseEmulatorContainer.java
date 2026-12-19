package io.github.justedlev.firebase.testcontainers;

import org.jspecify.annotations.Nullable;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.Objects;

/**
 * Testcontainers container for the Firebase Emulator Suite, running the Authentication, Realtime Database and Cloud
 * Firestore emulators.
 * <p>
 * There is no official Firebase emulator image. By default this uses the community
 * <a href="https://github.com/AndreySenov/firebase-tools-docker">{@code andreysenov/firebase-tools}</a> image, which
 * bundles the Firebase CLI, the emulators and a JRE. Another image works if it provides the {@code firebase} CLI with
 * the emulators; declare it with {@link DockerImageName#asCompatibleSubstituteFor(DockerImageName)}.
 * <p>
 * Annotated with {@code @ServiceConnection}, the container provides
 * {@link io.github.justedlev.firebase.FirebaseEmulatorConnectionDetails} to the starter. The emulators accept any
 * project ID and run with open security rules unless {@link #withDatabaseRules(String)} or
 * {@link #withFirestoreRules(String)} set them; use a {@code demo-} project ID (the default is
 * {@value #DEFAULT_PROJECT_ID}) so the Firebase CLI needs no login.
 */
public class FirebaseEmulatorContainer extends GenericContainer<FirebaseEmulatorContainer> {
    /**
     * The default image, without a tag.
     */
    public static final DockerImageName DEFAULT_IMAGE_NAME = DockerImageName.parse("andreysenov/firebase-tools");
    /**
     * The default image tag, which is the Firebase CLI version.
     */
    public static final String DEFAULT_TAG = "15.40.0";
    /**
     * The default project ID passed to the emulators.
     */
    public static final String DEFAULT_PROJECT_ID = "demo-project";
    /**
     * Authentication emulator port inside the container.
     */
    public static final int AUTH_PORT = 9099;
    /**
     * Realtime Database emulator port inside the container.
     */
    public static final int DATABASE_PORT = 9000;
    /**
     * Cloud Firestore emulator port inside the container.
     */
    public static final int FIRESTORE_PORT = 8080;

    static final String WORKING_DIRECTORY = "/home/node";
    private static final String DATABASE_RULES_FILE = "database.rules.json";
    private static final String FIRESTORE_RULES_FILE = "firestore.rules";

    private String projectId = DEFAULT_PROJECT_ID;
    private @Nullable String databaseRules;
    private @Nullable String firestoreRules;

    /**
     * Creates a container from {@value #DEFAULT_TAG} of the {@link #DEFAULT_IMAGE_NAME default image}.
     */
    public FirebaseEmulatorContainer() {
        this(DEFAULT_IMAGE_NAME.withTag(DEFAULT_TAG));
    }

    /**
     * Creates a container from the given image.
     *
     * @param dockerImageName the image name, such as {@code andreysenov/firebase-tools:15.40.0}
     */
    public FirebaseEmulatorContainer(String dockerImageName) {
        this(DockerImageName.parse(dockerImageName));
    }

    /**
     * Creates a container from the given image.
     *
     * @param dockerImageName the default image or one declared as a compatible substitute for it
     */
    public FirebaseEmulatorContainer(DockerImageName dockerImageName) {
        super(dockerImageName);
        dockerImageName.assertCompatibleWith(DEFAULT_IMAGE_NAME);
        withExposedPorts(AUTH_PORT, DATABASE_PORT, FIRESTORE_PORT);
        withWorkingDirectory(WORKING_DIRECTORY);
        waitingFor(Wait.forLogMessage(".*All emulators ready.*", 1).withStartupTimeout(Duration.ofMinutes(2)));
    }

    /**
     * Sets the project ID the emulators start with.
     *
     * @param projectId the project ID; prefer a {@code demo-} project ID
     * @return this container
     */
    public FirebaseEmulatorContainer withProjectId(String projectId) {
        this.projectId = Objects.requireNonNull(projectId, "projectId must not be null");
        return self();
    }

    /**
     * Sets the Realtime Database security rules. Without them the emulator allows all reads and writes.
     *
     * @param rules the rules JSON, as in a {@code database.rules.json} file
     * @return this container
     */
    public FirebaseEmulatorContainer withDatabaseRules(String rules) {
        this.databaseRules = Objects.requireNonNull(rules, "rules must not be null");
        return self();
    }

    /**
     * Sets the Cloud Firestore security rules. Without them the emulator allows all reads and writes.
     *
     * @param rules the rules, as in a {@code firestore.rules} file
     * @return this container
     */
    public FirebaseEmulatorContainer withFirestoreRules(String rules) {
        this.firestoreRules = Objects.requireNonNull(rules, "rules must not be null");
        return self();
    }

    @Override
    protected void configure() {
        withCopyToContainer(Transferable.of(firebaseJson()), WORKING_DIRECTORY + "/firebase.json");
        if (databaseRules != null) {
            withCopyToContainer(Transferable.of(databaseRules), WORKING_DIRECTORY + "/" + DATABASE_RULES_FILE);
        }
        if (firestoreRules != null) {
            withCopyToContainer(Transferable.of(firestoreRules), WORKING_DIRECTORY + "/" + FIRESTORE_RULES_FILE);
        }
        withCommand("firebase", "emulators:start", "--project", projectId, "--only", "auth,database,firestore");
    }

    /**
     * The Firebase CLI configuration: every emulator listens on all interfaces so that the mapped ports work, and
     * {@code singleProjectMode} is off so that apps with any project ID can share the container.
     */
    String firebaseJson() {
        var json = new StringBuilder("{\n");
        if (databaseRules != null) {
            json.append("  \"database\": { \"rules\": \"").append(DATABASE_RULES_FILE).append("\" },\n");
        }
        if (firestoreRules != null) {
            json.append("  \"firestore\": { \"rules\": \"").append(FIRESTORE_RULES_FILE).append("\" },\n");
        }
        return json.append("""
                  "emulators": {
                    "singleProjectMode": false,
                    "auth": { "host": "0.0.0.0", "port": %d },
                    "database": { "host": "0.0.0.0", "port": %d },
                    "firestore": { "host": "0.0.0.0", "port": %d },
                    "ui": { "enabled": false }
                  }
                }
                """.formatted(AUTH_PORT, DATABASE_PORT, FIRESTORE_PORT)).toString();
    }

    /**
     * Returns the project ID the emulators run with.
     *
     * @return the project ID
     */
    public String getProjectId() {
        return projectId;
    }

    /**
     * Returns the Authentication emulator address as reachable from the host.
     *
     * @return the address as {@code host:port}
     */
    public String getAuthHost() {
        return address(AUTH_PORT);
    }

    /**
     * Returns the Realtime Database emulator address as reachable from the host.
     *
     * @return the address as {@code host:port}
     */
    public String getDatabaseHost() {
        return address(DATABASE_PORT);
    }

    /**
     * Returns the Cloud Firestore emulator address as reachable from the host.
     *
     * @return the address as {@code host:port}
     */
    public String getFirestoreHost() {
        return address(FIRESTORE_PORT);
    }

    private String address(int port) {
        return getHost() + ":" + getMappedPort(port);
    }
}
