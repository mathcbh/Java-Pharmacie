package com.pharmacie.view.components;

import com.pharmacie.model.Utilisateur;
import com.pharmacie.util.Icons;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * NavBar component - Top navigation bar inspired by DashboardFx.
 * Contains breadcrumb, badges, and user section.
 */
public class NavBar extends HBox {

    private Label breadcrumbLabel;
    private Label notificationCount;
    private Label messageCount;
    private Label userNameLabel;
    private Label userRoleLabel;
    private Label userAvatarLabel;

    private Runnable onNotificationClick;
    private Runnable onMessageClick;
    private Runnable onUserClick;

    public NavBar() {
        setId("navbar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(15);

        // Left section - Breadcrumb
        HBox leftSection = createLeftSection();

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Right section - Badges + User
        HBox rightSection = createRightSection();

        getChildren().addAll(leftSection, spacer, rightSection);
    }

    private HBox createLeftSection() {
        HBox left = new HBox(10);
        left.setAlignment(Pos.CENTER_LEFT);

        breadcrumbLabel = new Label("Dashboard");
        breadcrumbLabel.getStyleClass().add("navbar-title");

        left.getChildren().add(breadcrumbLabel);
        return left;
    }

    private HBox createRightSection() {
        HBox right = new HBox(10);
        right.setAlignment(Pos.CENTER_RIGHT);

        // Notification badge
        StackPane notificationBadge = createBadge(Icons.notification(), "5", true);
        notificationBadge.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent e) {
                if (onNotificationClick != null) {
                    onNotificationClick.run();
                }
            }
        });

        // User section
        HBox userSection = createUserSection();
        userSection.setOnMouseClicked(new EventHandler<MouseEvent>() {
            @Override
            public void handle(MouseEvent e) {
                if (onUserClick != null) {
                    onUserClick.run();
                }
            }
        });

        right.getChildren().addAll(notificationBadge, userSection);
        return right;
    }

    private StackPane createBadge(Node iconNode, String count, boolean isNotification) {
        StackPane badge = new StackPane();
        badge.getStyleClass().add("navbar-badge");

        badge.getChildren().add(iconNode);

        Label countLabel = new Label(count);
        countLabel.getStyleClass().add("navbar-badge-count");
        StackPane.setAlignment(countLabel, Pos.TOP_RIGHT);
        countLabel.setTranslateX(8);
        countLabel.setTranslateY(-5);

        if (isNotification) {
            notificationCount = countLabel;
        } else {
            messageCount = countLabel;
        }

        badge.getChildren().add(countLabel);
        return badge;
    }

    private HBox createUserSection() {
        HBox userBox = new HBox(10);
        userBox.getStyleClass().add("navbar-user");
        userBox.setAlignment(Pos.CENTER);

        // Avatar
        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("navbar-user-avatar");

        userAvatarLabel = new Label("JD");
        userAvatarLabel.getStyleClass().add("navbar-user-avatar-text");
        avatar.getChildren().add(userAvatarLabel);

        // Info
        VBox userInfo = new VBox(2);
        userInfo.setAlignment(Pos.CENTER_LEFT);

        userNameLabel = new Label("John Doe");
        userNameLabel.getStyleClass().add("navbar-user-name");

        userRoleLabel = new Label("Pharmacien");
        userRoleLabel.getStyleClass().add("navbar-user-role");

        userInfo.getChildren().addAll(userNameLabel, userRoleLabel);

        // Dropdown arrow
        Node arrow = Icons.withSize(Icons.withColor(Icons.chevronDown(), "#999999"), 12);

        userBox.getChildren().addAll(avatar, userInfo, arrow);
        return userBox;
    }

    // Public methods to update content
    public void setBreadcrumb(String text) {
        breadcrumbLabel.setText(text);
    }

    public void setUser(Utilisateur user) {
        if (user != null) {
            String fullName = user.getPrenom() + " " + user.getNom();
            userNameLabel.setText(fullName);
            userRoleLabel.setText(user.getRole());

            // Avatar initials
            String initials = "";
            if (user.getPrenom() != null && !user.getPrenom().isEmpty()) {
                initials += user.getPrenom().charAt(0);
            }
            if (user.getNom() != null && !user.getNom().isEmpty()) {
                initials += user.getNom().charAt(0);
            }
            userAvatarLabel.setText(initials.toUpperCase());
        }
    }

    public void setNotificationCount(int count) {
        notificationCount.setText(String.valueOf(count));
        notificationCount.setVisible(count > 0);
    }

    public void setMessageCount(int count) {
        messageCount.setText(String.valueOf(count));
        messageCount.setVisible(count > 0);
    }

    public void setOnNotificationClick(Runnable action) {
        this.onNotificationClick = action;
    }

    public void setOnMessageClick(Runnable action) {
        this.onMessageClick = action;
    }

    public void setOnUserClick(Runnable action) {
        this.onUserClick = action;
    }
}
