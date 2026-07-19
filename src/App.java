import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class App {
    private String[] driverNames;
    private String[] routes;
    private int[] rideCapacities;
    private int[] currentPassengers;
    private double[] carbonSaved;

    private int rideCount;
    private int entryIndex;

    private JFrame entryFrame;
    private JFrame mainFrame;
    private JTextField driverField;
    private JTextField routeField;
    private JTextField capacityField;
    private JTextField carbonField;
    private JComboBox<String> rideSelector;
    private JTextArea outputArea;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().init());
    }

    private void init() {
        rideCount = askForRideCount();
        if (rideCount <= 0) return;

        driverNames = new String[rideCount];
        routes = new String[rideCount];
        rideCapacities = new int[rideCount];
        currentPassengers = new int[rideCount];
        carbonSaved = new double[rideCount];

        showEntryWindow();
    }

    private int askForRideCount() {
        while (true) {
            String input = JOptionPane.showInputDialog(
				null,
				"How many rides should be created?",
				"RideShare Buddy",
				JOptionPane.QUESTION_MESSAGE
			);

            if (input == null) return 0;

            try {
                int value = Integer.parseInt(input.trim());
                if (value > 0) return value;
            } catch (NumberFormatException _) {}

			showError("Please enter a whole number greater than 0.");
        }
    }

    private void showEntryWindow() {
        entryFrame = new JFrame("RideShare Buddy");
        entryFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        entryFrame.setSize(460, 300);
        entryFrame.setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        // formPanel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        form.add(new JLabel("Driver:"));
        driverField = new JTextField();
        form.add(driverField);

        form.add(new JLabel("Route:"));
        routeField = new JTextField();
        form.add(routeField);

        form.add(new JLabel("Capacity:"));
        capacityField = new JTextField();
        form.add(capacityField);

        form.add(new JLabel("CO2 saved per ride (kg):"));
        carbonField = new JTextField();
        form.add(carbonField);

		populateRideFields();

		Box main = Box.createVerticalBox();
		main.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JButton btn = new JButton("Save Ride");
        btn.addActionListener(e -> saveRide());
		btn.setAlignmentX(Component.CENTER_ALIGNMENT);
		form.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

		main.add(form);
        main.add(btn);

        entryFrame.add(main, BorderLayout.CENTER);
        entryFrame.setVisible(true);
    }

	private String generateDriverName() {
		String[] names = {
			"Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot",
            "Golf", "Hotel", "India", "Juliet", "Kilo", "Lima",
            "Mike", "November", "Oscar", "Papa", "Quebec", "Romeo",
            "Sierra", "Tango", "Uniform", "Victor", "Whiskey", "X-ray",
            "Yankee", "Zulu"
		};

		int index = (int)(Math.random() * names.length);
		return names[index];
	}

	private String generateRoute() {
		String[] locations = {
			"Main Campus", "West Campus", "SciTech Campus", "Fair Oaks", "Braddock",
			"Fairfax Station", "Burke", "Long Branch", "Oakton"
		};

		int index1 = (int)(Math.random() * locations.length);
		int index2 = (int)(Math.random() * locations.length);

		return locations[index1] + " -> " + locations[index2];
	}

	private int generateCapacity() {
		return (int)(Math.random() * 5) + 2;
	}

	private double generateCarbonSaved() {
		double amt = Math.random() * 20 + 5;

		// round to nearest hundredth
		return Math.round(amt * 100.0) / 100.0;
	}

    private void saveRide() {
        String driver = driverField.getText();
        String route = routeField.getText();

        if (driver.isEmpty() || route.isEmpty()) {
            showError("Driver name and route cannot be empty.");
            return;
        }

        int capacity;
        double carbon;

        try {
            capacity = Integer.parseInt(capacityField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Capacity must be an integer.");
            return;
        }

		try {
            carbon = Double.parseDouble(carbonField.getText().trim());
        } catch (NumberFormatException ex) {
            showError("CO2 saved must be a decimal number.");
            return;
        }

        driverNames[entryIndex] = driver;
        routes[entryIndex] = route;
        rideCapacities[entryIndex] = capacity;
        carbonSaved[entryIndex] = carbon;

        entryIndex++;

        if (entryIndex >= rideCount) {
            entryFrame.dispose();
            showMainWindow();
            return;
        }

        populateRideFields();
    }

	private void populateRideFields() {
		driverField.setText(generateDriverName());
        routeField.setText(generateRoute());
        capacityField.setText(String.valueOf(generateCapacity()));
        carbonField.setText(String.valueOf(generateCarbonSaved()));
	}

    private void showMainWindow() {
        mainFrame = new JFrame("RideShare Buddy");
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setSize(700, 600);
        mainFrame.setLocationRelativeTo(null);

		Box main = Box.createVerticalBox();
		main.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        rideSelector = new JComboBox<>();
        for (int i = 0; i < rideCount; i++) {
            rideSelector.addItem(getLabelForRide(i));
        }

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JButton viewButton = new JButton("View Rides");
        viewButton.addActionListener(e -> displayAvailableRides());

        JButton joinButton = new JButton("Join Ride");
        joinButton.addActionListener(e -> joinSelectedRide());

        JButton leaveButton = new JButton("Leave Ride");
        leaveButton.addActionListener(e -> leaveSelectedRide());

        JButton ecoButton = new JButton("View Eco Alerts");
        ecoButton.addActionListener(e -> showEcoAlerts());

        JButton summaryButton = new JButton("View Ride Summary");
        summaryButton.addActionListener(e -> showRideSummary());

        buttonPanel.add(viewButton);
        buttonPanel.add(joinButton);
        buttonPanel.add(leaveButton);
        buttonPanel.add(ecoButton);
        buttonPanel.add(summaryButton);

		outputArea = new JTextArea();
		outputArea.setEditable(false);
		outputArea.setCursor(null);
		outputArea.setOpaque(false);
		outputArea.setFocusable(false);
		outputArea.setLineWrap(true);
		outputArea.setWrapStyleWord(true);

		main.add(rideSelector);
		main.add(buttonPanel);
		main.add(outputArea);

		mainFrame.add(main, BorderLayout.CENTER);
		mainFrame.setVisible(true);
    }

    private String getLabelForRide(int index) {
		String seats = currentPassengers[index] + "/" + rideCapacities[index];

        return routes[index] + " (" + driverNames[index] + ", " + seats + ")";
    }

    private void displayAvailableRides() {
        String str = "Available rides:\n\n";

        for (int i = 0; i < rideCount; i++) {
			str += (i + 1) + ". " + getLabelForRide(i) + "\n";
        }

        outputArea.setText(str);
    }

    private void joinSelectedRide() {
        int index = rideSelector.getSelectedIndex();

        if (index < 0) {
            showError("No ride selected.");
            return;
        }

        if (currentPassengers[index] >= rideCapacities[index]) {
            showError("Unable to join full ride.");
            return;
        }

        currentPassengers[index]++;

        refreshRideSelector(index);

        outputArea.setText("Joined the ride from " + routes[index] + " with driver " + driverNames[index] + ".");
    }

    private void leaveSelectedRide() {
        int index = rideSelector.getSelectedIndex();

        if (index < 0) {
            showError("No ride selected.");
            return;
        }

        if (currentPassengers[index] == 0) {
            showError("Unable to leave ride with no passengers.");
            return;
        }

        currentPassengers[index]--;
        refreshRideSelector(index);

        outputArea.setText("Left the ride from " + routes[index] + " with driver " + driverNames[index] + ".");
    }

    private void refreshRideSelector(int selectedIndex) {
        rideSelector.removeAllItems();
        for (int i = 0; i < rideCount; i++) {
            rideSelector.addItem(getLabelForRide(i));
        }
        rideSelector.setSelectedIndex(selectedIndex);
    }

    private void showEcoAlerts() {
        int rideIndex = 0;
        double mostCarbonSaved = carbonSaved[0];

        for (int i = 1; i < rideCount; i++) {
            if (currentPassengers[i] > currentPassengers[rideIndex]) {
                rideIndex = i;
            }
            if (carbonSaved[i] > mostCarbonSaved) {
                mostCarbonSaved = carbonSaved[i];
            }
        }

        String str = "Eco alerts:\n\n";
		str += "Most popular ride: " + getLabelForRide(rideIndex) + "\n";
		str += "Most carbon saved: " + mostCarbonSaved + " kg";

        outputArea.setText(str);
    }

    private void showRideSummary() {
        String str = "Ride summary:\n\n";

        double totalCarbon = 0;
        boolean joinedAnyRide = false;

        for (int i = 0; i < rideCount; i++) {
            if (currentPassengers[i] > 0) {
                joinedAnyRide = true;
                totalCarbon += carbonSaved[i] * currentPassengers[i];

                str += "Joined: " + getLabelForRide(i) + "\n";
            }
        }

		if (!joinedAnyRide) {
			str += joinedAnyRide ? "" : "No rides\n";
		}

		str += "\n";
		str += "Total estimated CO2 saved: " + totalCarbon + " kg";
        outputArea.setText(str);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
			mainFrame != null ? mainFrame : entryFrame,
			message,
			"RideShare Buddy",
			JOptionPane.ERROR_MESSAGE
		);
    }
}
