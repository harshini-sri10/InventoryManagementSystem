#include <stdio.h>
#include <stdlib.h>
#include <string.h>

struct Book {
    char title[100];
    char author[100];
    int year;
};

struct Book library[100];   // Maximum 100 books
int bookCount = 0;

void addBook();
void displayBooks();
void listBooksByAuthor();
void countBooks();

int main() {
    int choice;

    while (1) {
        printf("\n===== Library Management System =====\n");
        printf("1. Add Book Details\n");
        printf("2. Display Book Details\n");
        printf("3. List All Books of Given Author\n");
        printf("4. List the Count of Books in the Library\n");
        printf("5. Exit\n");
        printf("Enter your choice: ");

        // Check if scanf reads a valid integer
        if (scanf("%d", &choice) != 1) {
            printf("Invalid input. Please enter a number.\n");
            // Clear the input buffer
            while (getchar() != '\n');
            continue;
        }

        switch (choice) {
            case 1:
                addBook();
                break;
            case 2:
                displayBooks();
                break;
            case 3:
                listBooksByAuthor();
                break;
            case 4:
                countBooks();
                break;
            case 5:
                printf("Exiting the program. Goodbye!\n");
                exit(0);
            default:
                printf("Invalid choice. Please try again.\n");
        }
    }
    return 0;
}

void addBook() {
    if (bookCount >= 100) {
        printf("Library is full! Cannot add more books.\n");
        return;
    }

    getchar(); // Clear leftover newline
    printf("Enter Title: ");
    fgets(library[bookCount].title, sizeof(library[bookCount].title), stdin);
    library[bookCount].title[strcspn(library[bookCount].title, "\n")] = '\0'; // remove newline

    printf("Enter Author: ");
    fgets(library[bookCount].author, sizeof(library[bookCount].author), stdin);
    library[bookCount].author[strcspn(library[bookCount].author, "\n")] = '\0';

    printf("Enter Year: ");
    scanf("%d", &library[bookCount].year);

    bookCount++;
    printf("Book added successfully!\n");
}

void displayBooks() {
    if (bookCount == 0) {
        printf("No books available in the library.\n");
        return;
    }

    printf("\n--- Book Details ---\n");
    for (int i = 0; i < bookCount; i++) {
        printf("Book %d:\n", i + 1);
        printf("Title : %s\n", library[i].title);
        printf("Author: %s\n", library[i].author);
        printf("Year  : %d\n", library[i].year);
        printf("-------------------------\n");
    }
}

void listBooksByAuthor() {
    if (bookCount == 0) {
        printf("No books available in the library.\n");
        return;
    }

    char searchAuthor[100];
    getchar(); // Clear newline
    printf("Enter Author Name: ");
    fgets(searchAuthor, sizeof(searchAuthor), stdin);
    searchAuthor[strcspn(searchAuthor, "\n")] = '\0';

    int found = 0;
    printf("\nBooks by %s:\n", searchAuthor);
    for (int i = 0; i < bookCount; i++) {
        if (strcmp(library[i].author, searchAuthor) == 0) {
            printf("- %s (%d)\n", library[i].title, library[i].year);
            found = 1;
        }
    }

    if (!found)
        printf("No books found by this author.\n");
}

void countBooks() {
    printf("Total number of books in the library: %d\n", bookCount);
}
