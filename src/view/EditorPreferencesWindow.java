package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

import data.ButtonsOptions;
import localization.LocalizationManager;
import main.TileEditor;
import utils.OSDetector;
import utils.Utils;

public class EditorPreferencesWindow {
	
	private TileEditor tileEditor;

	public EditorPreferencesWindow(TileEditor tileEditor) {
		this.tileEditor = tileEditor;
	}
	
    private JTextField createStyledTextField(String initialText) {
        JTextField field = new JTextField(initialText);
        field.setPreferredSize(new Dimension(0, 34));
        field.setFont(field.getFont().deriveFont(13f));
        return field;
    }

    private void addFormLabel(JPanel panel, String text, GridBagConstraints gbc, int row) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(12f));
        gbc.insets = new Insets(4, 2, 2, 2);
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(label, gbc);
    }
    
    //used in the new setting called preferences in the file menu to change settings on the fly
    public void showPreferencesDialog() {
        LocalizationManager loc = LocalizationManager.getInstance();
        
        JTextField pathField = createStyledTextField(tileEditor.getLoadedSetup().getResourceBasePath());
        JTextField tileSizeField = createStyledTextField(tileEditor.getLoadedSetup().getTileSize() + "");
        JTextField animationDurationField = createStyledTextField(Long.toString(tileEditor.getLoadedSetup().getFrameDuration()));
        
        JCheckBox readIdUniqueCheckBox = new JCheckBox(loc.getString("startup_load_ids"));
        readIdUniqueCheckBox.setFont(readIdUniqueCheckBox.getFont().deriveFont(13f));
        readIdUniqueCheckBox.setSelected(Utils.idFilterState);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.setPreferredSize(new Dimension(400, 320));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        int row = 0;

        JLabel detailsTitle = new JLabel(loc.getString("menu_preferences").toUpperCase());
        detailsTitle.setFont(detailsTitle.getFont().deriveFont(Font.BOLD, 12f));
        gbc.insets = new Insets(0, 2, 12, 2);
        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(detailsTitle, gbc);

        String osExample = switch (OSDetector.detectOS()) {
            case "Windows" -> "C:/MyAssets";
            case "macOS" -> "/Users/name/MyAssets";
            default -> "/home/name/MyAssets";
        };
        addFormLabel(panel, loc.getFormattedString("startup_path_label", osExample), gbc, row++);
        
        JButton browseButton = new JButton(loc.getString("startup_browse"));
        browseButton.setPreferredSize(new Dimension(95, 34));
        browseButton.setFocusPainted(false);
        browseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (chooser.showOpenDialog(tileEditor.getMainFrame()) == JFileChooser.APPROVE_OPTION) {
                pathField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        
        JPanel pathGroup = new JPanel(new BorderLayout(8, 0));
        pathGroup.add(pathField, BorderLayout.CENTER);
        pathGroup.add(browseButton, BorderLayout.EAST);
        
        gbc.insets = new Insets(0, 2, 10, 2);
        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(pathGroup, gbc);

        addFormLabel(panel, loc.getString("startup_tile_label"), gbc, row++);
        gbc.insets = new Insets(0, 2, 10, 2);
        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(tileSizeField, gbc);

        addFormLabel(panel, loc.getString("startup_anim_label"), gbc, row++);
        gbc.insets = new Insets(0, 2, 10, 2);
        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(animationDurationField, gbc);

        gbc.insets = new Insets(4, 2, 10, 2);
        gbc.gridx = 0; gbc.gridy = row++;
        panel.add(readIdUniqueCheckBox, gbc);

        Object[] options = new Object[] {ButtonsOptions.Save, ButtonsOptions.Cancel};
        int result = JOptionPane.showOptionDialog(
            tileEditor.getMainFrame(),
            panel,
            loc.getString("menu_preferences"),
            JOptionPane.YES_NO_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            options,
            options[0]
        );

        //clicked on save
        if (result == 0) {
            String assetPath = pathField.getText().trim();
            String tileSize = tileSizeField.getText().trim();
            String animationDuration = animationDurationField.getText().trim();

            if (!tileSize.matches("\\d+") || Integer.parseInt(tileSize) <= 0) {
                 JOptionPane.showMessageDialog(tileEditor.getMainFrame(), loc.getString("startup_invalid_tile"), loc.getString("startup_error_title"), JOptionPane.ERROR_MESSAGE);
                 return;
            }
            
            if (!animationDuration.matches("\\d+") || Integer.parseInt(animationDuration) <= 0) {
                 JOptionPane.showMessageDialog(tileEditor.getMainFrame(), loc.getString("startup_invalid_anim"), loc.getString("startup_error_title"), JOptionPane.ERROR_MESSAGE);
                 return;
            }
            
            //apply changes
            tileEditor.getLoadedSetup().setResourceBasePath(assetPath);
            tileEditor.getLoadedSetup().setTileSize(Integer.parseInt(tileSize));
            tileEditor.getCanvas().getCanvasRenderer().setTileSize(Integer.parseInt(tileSize));
            tileEditor.getLoadedSetup().setFrameDuration(Long.parseLong(animationDuration));

            //update UI just in case
            if (tileEditor.getCanvas() != null && tileEditor.getCanvas().getMapState() != null) {
                tileEditor.getCanvas().getMapState().getCacheData().setCanQuickSave(true);
                if (tileEditor.getStatusInfoBar() != null) {
                    tileEditor.getStatusInfoBar().updateStatusUI();
                }
            }
            
            //save the state of the id filter
            Utils.idFilterState = readIdUniqueCheckBox.isSelected();
            
            //save the map here
            File saveMap = tileEditor.getCanvas().getMapState().getCacheData().getCachedSavedLocation();
            tileEditor.getCanvas().getMapExporter().saveMap(saveMap, false);
            
            JOptionPane.showMessageDialog(
                tileEditor.getMainFrame(),
                loc.getString("preference_restart_message"),
                loc.getString("preference_restart_title"),
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }
}
