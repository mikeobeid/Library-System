package client.Controllers;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * A utility class that provides methods to initialize JavaFX TableViews with appropriate column mappings
 * and placeholders when no data is available.
 */
public class TableInitializer {

    /**
     * Initializes the subscriber TableView with appropriate column mappings and placeholder text.
     *
     * @param subscriberTableView The TableView to be initialized for subscriber data.
     * @param idColumn Column for the subscriber ID.
     * @param nameColumn Column for the subscriber name.
     * @param phoneColumn Column for the subscriber phone number.
     * @param emailColumn Column for the subscriber email.
     * @param cardNumberColumn Column for the subscriber card number.
     * @param statusColumn Column for the subscriber status.
     */
    public static void initializeSubscriberTable(TableView<?> subscriberTableView,
                                                 TableColumn<?, ?> idColumn,
                                                 TableColumn<?, ?> nameColumn,
                                                 TableColumn<?, ?> phoneColumn,
                                                 TableColumn<?, ?> emailColumn,
                                                 TableColumn<?, ?> cardNumberColumn,
                                                 TableColumn<?, ?> statusColumn) {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        cardNumberColumn.setCellValueFactory(new PropertyValueFactory<>("cardNumber"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        subscriberTableView.setPlaceholder(new Label("No subscribers available"));
    }

    /**
     * Initializes the history TableView with appropriate column mappings and placeholder text.
     *
     * @param historyTableView The TableView to be initialized for book borrowing history data.
     * @param bookIdColumn Column for the book ID.
     * @param borrowDateColumn Column for the borrow date.
     * @param dueDateColumn Column for the due date.
     * @param returnDateColumn Column for the return date.
     * @param notesColumn Column for any additional notes.
     */
    public static void initializeHistoryTable(TableView<?> historyTableView,
                                              TableColumn<?, ?> bookIdColumn,
                                              TableColumn<?, ?> borrowDateColumn,
                                              TableColumn<?, ?> dueDateColumn,
                                              TableColumn<?, ?> returnDateColumn,
                                              TableColumn<?, ?> notesColumn) {
        bookIdColumn.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        borrowDateColumn.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        dueDateColumn.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        returnDateColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        notesColumn.setCellValueFactory(new PropertyValueFactory<>("notes"));
        historyTableView.setPlaceholder(new Label("No history available"));
    }

    /**
     * Initializes the book TableView with appropriate column mappings and placeholder text.
     *
     * @param bookTableView The TableView to be initialized for book data.
     * @param idBookColumn Column for the book ID.
     * @param titleColumn Column for the book title.
     * @param authorColumn Column for the book author.
     * @param subjectColumn Column for the book subject.
     * @param availabilityColumn Column for book availability status.
     * @param copiesColumn Column for the number of available copies.
     * @param locationColumn Column for the book location.
     * @param returnColumn Column for the book return date.
     */
    public static void initializeBookTable(TableView<?> bookTableView,
                                           TableColumn<?, Integer> idBookColumn,
                                           TableColumn<?, String> titleColumn,
                                           TableColumn<?, String> authorColumn,
                                           TableColumn<?, String> subjectColumn,
                                           TableColumn<?, String> availabilityColumn,
                                           TableColumn<?, Integer> copiesColumn,
                                           TableColumn<?, String> locationColumn,
                                           TableColumn<?, String> returnColumn) {
        idBookColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        authorColumn.setCellValueFactory(new PropertyValueFactory<>("author"));
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subject"));
        availabilityColumn.setCellValueFactory(new PropertyValueFactory<>("availability"));
        copiesColumn.setCellValueFactory(new PropertyValueFactory<>("copies"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        returnColumn.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        bookTableView.setPlaceholder(new Label("No Books found"));
    }


}
