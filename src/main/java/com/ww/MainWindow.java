package com.ww;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Vector;
import java.util.stream.Stream;
import java.awt.event.ActionEvent;

import com.ww.scraping.*;
import java.awt.GridLayout;
import javax.swing.JTabbedPane;
import javax.swing.JPanel;
import javax.swing.BoxLayout;
import javax.swing.JToolBar;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.DefaultComboBoxModel;
import com.ww.core.enums.RateType;
import javax.swing.JList;
import javax.swing.AbstractListModel;
import java.awt.CardLayout;
import com.ww.core.enums.UtilityType;
import com.ww.core.helpers.EnumHelpers;
import com.ww.core.helpers.ReportDatesGenerator;
import com.jgoodies.common.base.SystemUtils;
import com.ww.core.enums.City;
import com.ww.core.enums.GasUsageUnits;
import java.awt.FlowLayout;
import javax.swing.JScrollPane;

public class MainWindow {

	private JFrame frmPucoDataScraper;
	private JTextField textField;
	private JTextField txtMonthlyUsageElectric;
	private JTextField txtDemandElectric;
	private JTextField txtReactiveDemandElectric;
	private JTextField txtMonthlyUsageGas;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MainWindow window = new MainWindow();
					window.frmPucoDataScraper.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the application.
	 */
	public MainWindow() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		try {
			if (SystemUtils.IS_OS_LINUX) {
				UIManager.setLookAndFeel(new javax.swing.plaf.nimbus.NimbusLookAndFeel());
			} else {
				UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
			}
		} catch (ClassNotFoundException | InstantiationException | IllegalAccessException
				| UnsupportedLookAndFeelException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		frmPucoDataScraper = new JFrame();
		frmPucoDataScraper.setTitle("PUCO Data Scraper");
		frmPucoDataScraper.setBounds(100, 100, 636, 530);
		frmPucoDataScraper.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		GridBagLayout gridBagLayout = new GridBagLayout();
		gridBagLayout.columnWidths = new int[] { 434, 0 };
		gridBagLayout.rowHeights = new int[] { 268, 0 };
		gridBagLayout.columnWeights = new double[] { 1.0, Double.MIN_VALUE };
		gridBagLayout.rowWeights = new double[] { 1.0, Double.MIN_VALUE };
		frmPucoDataScraper.getContentPane().setLayout(gridBagLayout);

		JTabbedPane tabbedPane = new JTabbedPane(JTabbedPane.TOP);
		GridBagConstraints gbc_tabbedPane = new GridBagConstraints();
		gbc_tabbedPane.insets = new Insets(0, 5, 0, 5);
		gbc_tabbedPane.fill = GridBagConstraints.BOTH;
		gbc_tabbedPane.anchor = GridBagConstraints.NORTHWEST;
		gbc_tabbedPane.gridx = 0;
		gbc_tabbedPane.gridy = 0;
		frmPucoDataScraper.getContentPane().add(tabbedPane, gbc_tabbedPane);

		JPanel simplePanel = new JPanel();
		tabbedPane.addTab("Simple", null, simplePanel, null);
		GridBagLayout gbl_simplePanel = new GridBagLayout();
		gbl_simplePanel.rowHeights = new int[] { 0, 0, 0, 106, 73, 0, 0 };
		gbl_simplePanel.columnWidths = new int[] { 0, 0 };
		gbl_simplePanel.columnWeights = new double[] { 1.0, 1.0 };
		gbl_simplePanel.rowWeights = new double[] { 0.0, 0.0, 1.0, 1.0, 0.0, 1.0, 0.0 };
		simplePanel.setLayout(gbl_simplePanel);

		JLabel lblMultInstructions = new JLabel(
				"Hold control/shift and click to select more than one option in lists.");
		GridBagConstraints gbc_lblMultInstructions = new GridBagConstraints();
		gbc_lblMultInstructions.gridwidth = 2;
		gbc_lblMultInstructions.insets = new Insets(0, 0, 5, 0);
		gbc_lblMultInstructions.gridx = 0;
		gbc_lblMultInstructions.gridy = 0;
		simplePanel.add(lblMultInstructions, gbc_lblMultInstructions);

		JLabel lblUtilityType = new JLabel("Utility Type");
		GridBagConstraints gbc_lblUtilityType = new GridBagConstraints();
		gbc_lblUtilityType.anchor = GridBagConstraints.WEST;
		gbc_lblUtilityType.insets = new Insets(0, 0, 5, 5);
		gbc_lblUtilityType.gridx = 0;
		gbc_lblUtilityType.gridy = 1;
		simplePanel.add(lblUtilityType, gbc_lblUtilityType);

		JScrollPane scrollCities = new JScrollPane();
		GridBagConstraints gbc_scrollCities = new GridBagConstraints();
		gbc_scrollCities.weighty = 1.0;
		gbc_scrollCities.fill = GridBagConstraints.BOTH;
		gbc_scrollCities.insets = new Insets(0, 0, 5, 0);
		gbc_scrollCities.gridx = 1;
		gbc_scrollCities.gridy = 3;
		simplePanel.add(scrollCities, gbc_scrollCities);
		City.values();

		JList<String> listCities = new JList<String>(new Vector<String>(EnumHelpers.getValuesAsStringList(City.class)));
		listCities.setSelectedIndex(0);
		scrollCities.setViewportView(listCities);

		JLabel lblReportDate = new JLabel("Report Date");
		GridBagConstraints gbc_lblReportDate = new GridBagConstraints();
		gbc_lblReportDate.anchor = GridBagConstraints.WEST;
		gbc_lblReportDate.insets = new Insets(0, 0, 5, 5);
		gbc_lblReportDate.gridx = 0;
		gbc_lblReportDate.gridy = 4;
		simplePanel.add(lblReportDate, gbc_lblReportDate);

		JScrollPane scrollReportDates = new JScrollPane();
		GridBagConstraints gbc_scrollReportDates = new GridBagConstraints();
		gbc_scrollReportDates.weighty = 1.0;
		gbc_scrollReportDates.fill = GridBagConstraints.BOTH;
		gbc_scrollReportDates.insets = new Insets(0, 0, 5, 0);
		gbc_scrollReportDates.gridx = 1;
		gbc_scrollReportDates.gridy = 4;
		simplePanel.add(scrollReportDates, gbc_scrollReportDates);

		JList<String> listReportDates = new JList<String>(
				new Vector<String>(ReportDatesGenerator.getCurrentReportDates()));
		listReportDates.setSelectedIndex(0);
		scrollReportDates.setViewportView(listReportDates);

		JPanel usagePanel = new JPanel();
		GridBagConstraints gbc_usagePanel = new GridBagConstraints();
		gbc_usagePanel.gridwidth = 2;
		gbc_usagePanel.insets = new Insets(0, 0, 5, 0);
		gbc_usagePanel.fill = GridBagConstraints.BOTH;
		gbc_usagePanel.gridx = 0;
		gbc_usagePanel.gridy = 5;
		simplePanel.add(usagePanel, gbc_usagePanel);
		usagePanel.setLayout(new CardLayout(0, 0));

		JComboBox cbUtilityType = new JComboBox();
		cbUtilityType.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				var layout = (CardLayout) usagePanel.getLayout();
				layout.show(usagePanel, cbUtilityType.getModel().getSelectedItem().toString());
			}
		});
		cbUtilityType.setModel(new DefaultComboBoxModel<Object>(UtilityType.values()));
		GridBagConstraints gbc_cbUtilityType = new GridBagConstraints();
		gbc_cbUtilityType.weighty = 1.0;
		gbc_cbUtilityType.insets = new Insets(0, 0, 5, 0);
		gbc_cbUtilityType.fill = GridBagConstraints.HORIZONTAL;
		gbc_cbUtilityType.gridx = 1;
		gbc_cbUtilityType.gridy = 1;
		simplePanel.add(cbUtilityType, gbc_cbUtilityType);

		JLabel lblRateType = new JLabel("Rate Type");
		GridBagConstraints gbc_lblRateType = new GridBagConstraints();
		gbc_lblRateType.anchor = GridBagConstraints.WEST;
		gbc_lblRateType.weightx = 1.0;
		gbc_lblRateType.insets = new Insets(0, 0, 5, 5);
		gbc_lblRateType.gridx = 0;
		gbc_lblRateType.gridy = 2;
		simplePanel.add(lblRateType, gbc_lblRateType);

		JList<String> listRateTypes = new JList<String>(
				new Vector<String>(EnumHelpers.getValuesAsStringList(RateType.class)));
		listRateTypes.setSelectedIndex(0);
		GridBagConstraints gbc_listRateTypes = new GridBagConstraints();
		gbc_listRateTypes.weighty = 1.0;
		gbc_listRateTypes.insets = new Insets(0, 0, 5, 0);
		gbc_listRateTypes.fill = GridBagConstraints.BOTH;
		gbc_listRateTypes.gridx = 1;
		gbc_listRateTypes.gridy = 2;
		simplePanel.add(listRateTypes, gbc_listRateTypes);

		JLabel lblCity = new JLabel("City");
		GridBagConstraints gbc_lblCity = new GridBagConstraints();
		gbc_lblCity.anchor = GridBagConstraints.WEST;
		gbc_lblCity.insets = new Insets(0, 0, 5, 5);
		gbc_lblCity.gridx = 0;
		gbc_lblCity.gridy = 3;
		simplePanel.add(lblCity, gbc_lblCity);

		JPanel electricUsagePane = new JPanel();
		usagePanel.add(electricUsagePane, UtilityType.Electric.toString());
		electricUsagePane.setLayout(new GridLayout(0, 4, 0, 10));

		JLabel lblMonthlyUsageElectric = new JLabel("Monthly Usage (kWh)");
		electricUsagePane.add(lblMonthlyUsageElectric);

		txtMonthlyUsageElectric = new JTextField();
		electricUsagePane.add(txtMonthlyUsageElectric);
		txtMonthlyUsageElectric.setColumns(10);

		JLabel lblDemandElectric = new JLabel("Demand (kW)");
		electricUsagePane.add(lblDemandElectric);

		txtDemandElectric = new JTextField();
		electricUsagePane.add(txtDemandElectric);
		txtDemandElectric.setColumns(10);

		JLabel lblReactiveDemandElectric = new JLabel("Reactive Demand (kVAR)");
		electricUsagePane.add(lblReactiveDemandElectric);

		txtReactiveDemandElectric = new JTextField();
		electricUsagePane.add(txtReactiveDemandElectric);
		txtReactiveDemandElectric.setColumns(10);

		JPanel gasUsagePane = new JPanel();
		FlowLayout fl_gasUsagePane = (FlowLayout) gasUsagePane.getLayout();
		fl_gasUsagePane.setHgap(0);
		fl_gasUsagePane.setAlignment(FlowLayout.LEFT);
		usagePanel.add(gasUsagePane, UtilityType.Gas.toString());

		JLabel lblNewLabel_7 = new JLabel("Monthly Usage");
		gasUsagePane.add(lblNewLabel_7);

		txtMonthlyUsageGas = new JTextField();
		gasUsagePane.add(txtMonthlyUsageGas);
		txtMonthlyUsageGas.setColumns(10);

		JComboBox cbUnitsGas = new JComboBox();
		cbUnitsGas.setModel(new DefaultComboBoxModel(GasUsageUnits.values()));
		gasUsagePane.add(cbUnitsGas);

		JButton btnNewButton = new JButton("Scrape PUCO");
		GridBagConstraints gbc_btnNewButton = new GridBagConstraints();
		gbc_btnNewButton.gridwidth = 2;
		gbc_btnNewButton.weightx = 1.0;
		gbc_btnNewButton.insets = new Insets(0, 5, 0, 0);
		gbc_btnNewButton.fill = GridBagConstraints.HORIZONTAL;
		gbc_btnNewButton.anchor = GridBagConstraints.NORTH;
		gbc_btnNewButton.gridx = 0;
		gbc_btnNewButton.gridy = 6;
		simplePanel.add(btnNewButton, gbc_btnNewButton);

		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				IPucoScraper scraper = new DefaultPucoScraper();
				scraper.scrape(null);
			}
		});

		JPanel bulkPanel = new JPanel();
		tabbedPane.addTab("Advanced - Bulk", null, bulkPanel, null);
		GridBagLayout gbl_bulkPanel = new GridBagLayout();
		gbl_bulkPanel.columnWidths = new int[] { 0, 241, 0 };
		gbl_bulkPanel.rowHeights = new int[] { 0, 0 };
		gbl_bulkPanel.columnWeights = new double[] { 0.0, 1.0, 1.0 };
		gbl_bulkPanel.rowWeights = new double[] { 1.0, Double.MIN_VALUE };
		bulkPanel.setLayout(gbl_bulkPanel);

		JLabel lblNewLabel = new JLabel("CSV File Location:");
		GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
		gbc_lblNewLabel.anchor = GridBagConstraints.EAST;
		gbc_lblNewLabel.insets = new Insets(0, 0, 0, 5);
		gbc_lblNewLabel.gridx = 0;
		gbc_lblNewLabel.gridy = 0;
		bulkPanel.add(lblNewLabel, gbc_lblNewLabel);

		JButton btnBrowse = new JButton("Browse");
		btnBrowse.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				JFileChooser chooser = new JFileChooser();
				FileNameExtensionFilter filter = new FileNameExtensionFilter("CSV Files", "csv");
				chooser.setFileFilter(filter);
				int returnVal = chooser.showOpenDialog(bulkPanel);
				if (returnVal == JFileChooser.APPROVE_OPTION) {
					textField.setText(chooser.getSelectedFile().getAbsolutePath());
				}
			}
		});

		textField = new JTextField();
		GridBagConstraints gbc_textField = new GridBagConstraints();
		gbc_textField.insets = new Insets(0, 0, 0, 5);
		gbc_textField.fill = GridBagConstraints.HORIZONTAL;
		gbc_textField.gridx = 1;
		gbc_textField.gridy = 0;
		bulkPanel.add(textField, gbc_textField);
		textField.setColumns(10);
		GridBagConstraints gbc_btnBrowse = new GridBagConstraints();
		gbc_btnBrowse.anchor = GridBagConstraints.WEST;
		gbc_btnBrowse.gridx = 2;
		gbc_btnBrowse.gridy = 0;
		bulkPanel.add(btnBrowse, gbc_btnBrowse);
	}

}
