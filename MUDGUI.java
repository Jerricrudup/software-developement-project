import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

	


public class MUDGUI extends JFrame {
    private final mud game;

    private final JLabel roomImageLabel = new JLabel();   // background of the whole window
    private final JLabel playerLabel = new JLabel();
    private final JProgressBar health = new JProgressBar(0, 100);
    private final JProgressBar defense = new JProgressBar(0, 100);
   
    private final TitledBorder roomNameBorder = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.RED, 5), "");
    private final JTextArea roomDescriptionArea = new JTextArea();
    private final JTextArea messageArea = new JTextArea(2, 20); // feedback + error messages
    private final DefaultListModel<String> exitsModel = new DefaultListModel<>();
    private final DefaultListModel<item> contentsModel = new DefaultListModel<>();
    private final DefaultListModel<item> inventoryModel = new DefaultListModel<>();
    private final JTextField commandField = new JTextField();
   

	

    public MUDGUI(mud game) {
        super("MAZE ADVENTURE — MAZE GAME");
        this.game = game;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 680);
        setLocationRelativeTo(null);

        roomImageLabel.setLayout(new BorderLayout(10, 10));
        setContentPane(roomImageLabel);

        // TOP LEFT: player box with two stat bars next to it.
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setOpaque(false);
        playerLabel.setIcon(loadScaledIcon("images/goodmob.png", 70, 70));
        playerLabel.setPreferredSize(new Dimension(70, 70));
        playerLabel.setBorder(BorderFactory.createLineBorder(Color.GREEN, 2));
        topPanel.add(playerLabel);
        health.setValue(100);
        health.setStringPainted(true);
        health.setString("Health");
        defense.setValue(100);
        defense.setStringPainted(true);
        defense.setString("Defense");

        JPanel statsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(250, 50));
        statsPanel.add(health);
        statsPanel.add(defense);
        topPanel.add(statsPanel);
        roomImageLabel.add(topPanel, BorderLayout.NORTH);

        // LEFT: inventory list running down the side.
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(180, 0));
        leftPanel.add(listPanel("Inventory", inventoryModel, true), BorderLayout.CENTER);
        leftPanel.setBorder(BorderFactory.createLineBorder(Color.ORANGE, 4));
        roomImageLabel.add(leftPanel, BorderLayout.WEST);

        // BOTTOM: room box (name on the border, description left, exits + items right)
        JPanel roomInfoPanel = new JPanel(new BorderLayout(6, 6));
        roomInfoPanel.setBorder(roomNameBorder);
        roomInfoPanel.setPreferredSize(new Dimension(0, 220));

        roomDescriptionArea.setEditable(false);
        roomDescriptionArea.setLineWrap(true);
        roomDescriptionArea.setWrapStyleWord(true);
        roomDescriptionArea.setFont(roomDescriptionArea.getFont().deriveFont(16f));
        roomDescriptionArea.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        roomInfoPanel.add(new JScrollPane(roomDescriptionArea), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        rightPanel.setPreferredSize(new Dimension(250, 0));
        rightPanel.add(listPanel("Exits", exitsModel, false));
        rightPanel.add(listPanel("rooms Items", contentsModel, true));
        roomInfoPanel.add(rightPanel, BorderLayout.EAST);

        // BOTTOM: command box, send button, and the message area for feedback/errors
        JPanel commandPanel = new JPanel(new BorderLayout(6, 6));
        JButton sendButton = new JButton("Send");
        commandPanel.add(commandField, BorderLayout.CENTER);
        commandPanel.add(sendButton, BorderLayout.EAST);

        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane messageScroll = new JScrollPane(messageArea);
        messageScroll.setBorder(BorderFactory.createTitledBorder("MAZE MASTER"));

        JPanel inputPanel = new JPanel(new BorderLayout(6, 6));
        inputPanel.setOpaque(false);
        inputPanel.add(commandPanel, BorderLayout.NORTH);
        inputPanel.add(messageScroll, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        bottomPanel.add(roomInfoPanel, BorderLayout.CENTER);
        bottomPanel.add(inputPanel, BorderLayout.SOUTH);
        roomImageLabel.add(bottomPanel, BorderLayout.SOUTH);

        // Pressing Enter or clicking Send runs the same listener.
        ActionListener submit = new SubmitListener();
        commandField.addActionListener(submit);
        sendButton.addActionListener(submit);

        refresh();                       // draw the starting room
        messageArea.setText("Welcome! type a direction to see where you will go");
    }

    private void refresh() {
        rooms room = game.getCurrentRoom();

        roomNameBorder.setTitle(room.getName());
        String text = room.getDescription();
        for (mob m : room.getMobs()) {
            text += "\n\nYou see a " + m.getName() + " here!";
        }
        roomDescriptionArea.setText(text);
        roomImageLabel.setIcon(loadScaledIcon(room.getImagePath(), 900, 750));

        exitsModel.clear();
        for (String exit : room.getExitNames()) {
            exitsModel.addElement(exit);
        }
        contentsModel.clear();
        for (item entry : room.getItems()) {
            contentsModel.addElement(entry);
        }
        inventoryModel.clear();
        for (item entry : game.getInventory()) {
            inventoryModel.addElement(entry);
        }
        health.setValue(game.getHealth());
        health.setString("Health " + game.getHealth());
        defense.setValue(game.getDefense());
        defense.setString("Defense " + game.getDefense());
        repaint(); // the border title is not a component, so ask for a repaint
    }

   
    private JPanel listPanel(String title, DefaultListModel<?> model, boolean showImages) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        JList<?> list = new JList<>(model);
        if (showImages) {
            list.setCellRenderer(new ItemCellRenderer());
            list.setFixedCellHeight(58);
        }
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

   
    private ImageIcon loadScaledIcon(String path, int width, int height) {
        ImageIcon original = new ImageIcon(path);
        if (original.getIconWidth() <= 0) {
            return new ImageIcon(); 
        }
        Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    
    private class ItemCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            if (value instanceof item) {
                item entry = (item) value;
                label.setText(entry.getName());
                label.setIcon(loadScaledIcon(entry.getImagePath(), 48, 42));
                label.setIconTextGap(10);
            }
            return label;
        }
    }

    private class SubmitListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent event) {
            String command = commandField.getText().trim();
            commandField.setText("");
            if (command.isEmpty()) {
                messageArea.setText("Please enter a command.");
                return;
            }
            String reply = game.processCommand(command); 
            messageArea.setText(reply);
            refresh();
            if (game.isFinished()) {
                dispose(); // close the window 
            }
        }
    }
}

/*

LEX CODE (dear lord, it's long)

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.TitledBorder;
import java.awt.FlowLayout;

//import MudGuiExample.ActionListenerAdapter;
//import MudGuiExample.ItemCellRenderer;
//import MudGuiExample.ItemEntry;

public class MUDGUI extends JFrame {
	
	//game window - run game here
	//display this game
	private MUD game;
	
    private final JLabel roomImageLabel = new JLabel();
    private final JLabel playerLabel = new JLabel();
    private final JProgressBar health = new JProgressBar(0, 100);
    private final JProgressBar defense = new JProgressBar(0, 100);
    
    private final TitledBorder roomNameBorder = BorderFactory.createTitledBorder(
    		BorderFactory.createLineBorder(java.awt.Color.RED, 5), "");
    
    private final JTextArea roomDescriptionArea = new JTextArea();
    private final JTextArea messageArea = new JTextArea(2, 20);
    private final DefaultListModel<String> exitsModel = new DefaultListModel<>();
    private final DefaultListModel<ItemEntry> contentsModel = new DefaultListModel<>();
    private final DefaultListModel<ItemEntry> inventoryModel = new DefaultListModel<>();
    private final JTextField commandField = new JTextField();
   
    
    //changed v
    public MUDGUI(MUD game) {
        super("MAZE ADVENTURE - MAZE GAME");
        this.game = game;
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 680);
        setLocationRelativeTo(null);
        //setLayout(new BorderLayout(10, 10));
        
        roomImageLabel.setLayout(new BorderLayout(10, 10));
        setContentPane(roomImageLabel);
        
        //center: room image and description
        //JPanel roomPanel = new JPanel(new BorderLayout(8, 8));
        //roomPanel.setBorder(BorderFactory.createTitledBorder("Current Room"));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setOpaque(false);
        playerLabel.setIcon(loadScaledIcon("images/goodguy.png", 70, 70));
        playerLabel.setLayout(new BorderLayout(10, 10));
        playerLabel.setPreferredSize(new Dimension(70, 70));
        playerLabel.setBorder(BorderFactory.createLineBorder(java.awt.Color.GREEN, 2));
        playerLabel.setOpaque(true);
        topPanel.add(playerLabel);
        
        health.setValue(100);
        health.setStringPainted(true);
        health.setString("Health");
        
        defense.setValue(100);
        defense.setStringPainted(true);
        defense.setString("Defense");
        
        JPanel statsPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(250, 50));
        statsPanel.add(health);
        statsPanel.add(defense);
        topPanel.add(statsPanel);
        roomImageLabel.add(topPanel, BorderLayout.NORTH);
        
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        leftPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));
        leftPanel.setPreferredSize(new Dimension(180, 0));
        leftPanel.add(listPanel("Inventory", inventoryModel, true), BorderLayout.CENTER);
        leftPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.ORANGE, 4));
        roomImageLabel.add(leftPanel, BorderLayout.WEST);
        
        JPanel roomInfoPanel = new JPanel(new BorderLayout(6,6));
        roomInfoPanel.setBorder(roomNameBorder);
        roomInfoPanel.setPreferredSize(new Dimension(0, 220));
        
        roomDescriptionArea.setEditable(false);
        roomDescriptionArea.setLineWrap(true);
        roomDescriptionArea.setWrapStyleWord(true);
        roomDescriptionArea.setFont(roomDescriptionArea.getFont().deriveFont(16f));
        roomDescriptionArea.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        roomInfoPanel.add(new JScrollPane(roomDescriptionArea), BorderLayout.CENTER);
        //roomInfoPanel.setBorder(BorderFactory.createLineBorder(java.awt.Color.RED, 5));
        
        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 6, 6));
        rightPanel.setPreferredSize(new Dimension(250, 0));
        rightPanel.add(listPanel("Exits", exitsModel, false));
        rightPanel.add(listPanel("Room Items", contentsModel, true));
        roomInfoPanel.add(rightPanel, BorderLayout.EAST);
        
        JPanel commandPanel = new JPanel(new BorderLayout(6, 6));
        JButton sendButton = new JButton("Send");
        commandPanel.add(commandField, BorderLayout.CENTER);
        commandPanel.add(sendButton, BorderLayout.EAST);
        
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        JScrollPane messageScroll = new JScrollPane(messageArea);
        messageScroll.setBorder(BorderFactory.createTitledBorder("MAZE MASTER"));
        
        JPanel inputPanel = new JPanel(new BorderLayout(6, 6));
        inputPanel.setOpaque(false);
        inputPanel.add(commandPanel, BorderLayout.NORTH);
        inputPanel.add(messageScroll, BorderLayout.SOUTH);
        
        JPanel bottomPanel = new JPanel(new BorderLayout(6, 6));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        bottomPanel.add(roomInfoPanel, BorderLayout.CENTER);
        bottomPanel.add(commandPanel, BorderLayout.SOUTH);
        roomImageLabel.add(bottomPanel, BorderLayout.SOUTH);

        //changed v
        commandField.addActionListener(e -> submitTypedCommand());
        sendButton.addActionListener(e -> submitTypedCommand());
        
        refresh();
        messageArea.setText("Welcome! Try a command!");
        //roomDescriptionArea.append("\n\nWelcome! Try a command!");
    }
    
    //added v
    private void submitTypedCommand() {
    	String text = commandField.getText();
    	commandField.setText("");
    	runCommand(text);
    }
    
    //added v
    private void runCommand(String text) {
    	String message = game.processCommand(text);
    	messageArea.setText(message);
    	refresh();
    	if (game.isFinished()) {
    		dispose();
    	}
    	else {
    		commandField.requestFocusInWindow();
    	}
    }
    
    private void refresh () {
    	Rooms room = game.player.getCurrentRoom();
    	
    	roomNameBorder.setTitle(room.getName());
    	roomDescriptionArea.setText(room.getDescription());
    	roomImageLabel.setIcon(loadScaledIcon(room.getImagePath(), 900, 600));
    	
    	exitsModel.clear();
    	for (String direction : room.getExitNames()) {
    		exitsModel.addElement(direction);
    	}
    	
    	
    	contentsModel.clear();
    	for (Items item : room.getItems()) {
    		contentsModel.addElement(new ItemEntry(item.name, item.imagePath));
    	}
    	for (MOB mob : game.getMobsInCurrentRoom()) {
    		contentsModel.addElement(new ItemEntry(mob.getName(), mob.getImage()));
    	}
    	
    	inventoryModel.clear();
    	for (Items item : game.player.getInventory().getItems()) {
    		inventoryModel.addElement(new ItemEntry(item.name, item.imagePath));
    	}
    }

    private JPanel listPanel(String title, DefaultListModel<?> model, boolean showImages) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        JList<?> list = new JList(model);
        if (showImages) {
            list.setCellRenderer(new ItemCellRenderer());
            list.setFixedCellHeight(58);
        }
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    //Loads an image and scales it to fit the requested display size.
    private ImageIcon loadScaledIcon(String path, int width, int height) {
        ImageIcon original = new ImageIcon(path);
        if (original.getIconWidth() <= 0) {
            return new ImageIcon(); // The file was not found or could not be loaded.
        }
        Image scaled = original.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    //Stores the display name and image path for one item.
    private static class ItemEntry {
        private final String name;
        private final String imagePath;

        ItemEntry(String name, String imagePath) {
            this.name = name;
            this.imagePath = imagePath;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    //Draws each item as a small image followed by its name.
    private class ItemCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean isSelected, boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
            if (value instanceof ItemEntry) {
                ItemEntry item = (ItemEntry) value;
                label.setText(item.name);
                label.setIcon(loadScaledIcon(item.imagePath, 48, 42));
                label.setIconTextGap(10);
            }
            return label;
        }
    }	
}
*/