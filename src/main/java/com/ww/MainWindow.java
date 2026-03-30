package com.ww;

import java.awt.CardLayout;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.filechooser.FileNameExtensionFilter;

import org.apache.logging.log4j.LogManager;
import org.openqa.selenium.manager.SeleniumManager;
import org.openqa.selenium.remote.RemoteWebDriver;

import com.jgoodies.common.base.SystemUtils;
import com.ww.core.IScrapeRequest;
import com.ww.core.enums.City;
import com.ww.core.enums.EntryType;
import com.ww.core.enums.GasUsageUnits;
import com.ww.core.enums.RateType;
import com.ww.core.enums.UtilityType;
import com.ww.core.helpers.EnumHelpers;
import com.ww.core.helpers.ReportDatesGenerator;
import com.ww.core.parsers.ElectricScrapeRequestParser;
import com.ww.gui.ScrapePucoActionListener;
import com.ww.scraping.DefaultPucoScraper;
import com.ww.scraping.IPucoScraper;

import javax.swing.JProgressBar;

public class MainWindow {

    private JFrame frmPucoDataScraper;

    private JTabbedPane tabbedPane;

    private JTextField csvFilePath;

    // Electric fields
    private JTextField txtMonthlyUsageElectric;
    private JTextField txtDemandElectric;
    private JTextField txtReactiveDemandElectric;

    // NEW Electric fields
    private JTextField txtNetServicePeakLoadElectric;
    private JTextField txtChoiceRatePerKwhOverride;

    // Gas fields
    private JTextField txtMonthlyUsageGas;

    private JComboBox<UtilityType> cbUtilityType;
    private JComboBox cbUnitsGas;

    private JList<String> listCities;
    private JList<String> listReportDates;
    private JList<String> listRateTypes;

    private JLabel lblNumRows;

    private JProgressBar progressBar;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    MainWindow window = new MainWindow();
                    window.frmPucoDataScraper.setVisible(true);

                    Logger.getLogger(RemoteWebDriver.class.getName()).setLevel(Level.FINEST);
                    Logger.getLogger(SeleniumManager.class.getName()).setLevel(Level.SEVERE);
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

    public String getCsvFilePath() {
        return csvFilePath.getText();
    }

    public String getMonthlyUsage() {
        if (cbUtilityType.getSelectedItem().equals(UtilityType.Electric)) {
            return txtMonthlyUsageElectric.getText();
        } else if (cbUtilityType.getSelectedItem().equals(UtilityType.Gas)) {
            return txtMonthlyUsageGas.getText();
        } else {
            throw new UnsupportedOperationException();
        }
    }

    public String getElectricDemand() {
        return txtDemandElectric.getText();
    }

    public String getElectricReactiveDemand() {
        return txtReactiveDemandElectric.getText();
    }

    // NEW getters (used by ElectricScrapeRequestParser)
    public String getElectricNetServicePeakLoad() {
        return txtNetServicePeakLoadElectric.getText();
    }

    public String getChoiceRatePerKwhOverride() {
        return txtChoiceRatePerKwhOverride.getText();
    }

    public UtilityType getUtilityType() {
        return (UtilityType) cbUtilityType.getSelectedItem();
    }

    public String getGasUnits() {
        return (String) cbUnitsGas.getSelectedItem();
    }

    public List<String> getSelectedCities() {
        return listCities.getSelectedValuesList();
    }

    public List<String> getSelectedMonths() {
        return listReportDates.getSelectedValuesList();
    }

    public List<String> getSelectedCustomerTypes() {
        return listRateTypes.getSelectedValuesList();
    }

    private EntryType getEntryType() {
        return tabbedPane.getTitleAt(tabbedPane.getSelectedIndex()).contains("Simple") ? EntryType.Simple : EntryType.Bulk;
    }

    public class ScrapeTask extends SwingWorker<Void, Integer> {
        List<IScrapeRequest> requests;
        int numRequestsDone = 0;

        public ScrapeTask(List<IScrapeRequest> requests) {
            this.requests = requests;
        }

        @Override
        protected Void doInBackground() throws Exception {
            for (IScrapeRequest iScrapeRequest : requests) {
                IPucoScraper scraper = new DefaultPucoScraper();

                Thread t = new Thread(() -> scraper.quitScraper());
                Runtime.getRuntime().addShutdownHook(t);

                scraper.scrape(iScrapeRequest);
                publish(1);
            }

            return null;
        }

        @Override
        protected void process(List<Integer> chunks) {
            numRequestsDone += chunks.size();
            lblNumRows.setText(numRequestsDone + "/" + requests.size());
            progressBar.setValue((int) Math.round(numRequestsDone * 100.0 / requests.size()));
        }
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
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        frmPucoDataScraper = new JFrame();
        frmPucoDataScraper.setTitle("PUCO Data Scraper");
        frmPucoDataScraper.setBounds(100, 100, 636, 530);
        frmPucoDataScraper.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        GridBagLayout gridBagLayout = new GridBagLayout();
        gridBagLayout.columnWidths = new int[] { 434, 0 };
        gridBagLayout.rowHeights = new int[] { 268, 0, 0 };
        gridBagLayout.columnWeights = new double[] { 1.0, Double.MIN_VALUE };
        gridBagLayout.rowWeights = new double[] { 1.0, 1.0, Double.MIN_VALUE };
        frmPucoDataScraper.getContentPane().setLayout(gridBagLayout);

        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        GridBagConstraints gbc_tabbedPane = new GridBagConstraints();
        gbc_tabbedPane.insets = new Insets(0, 5, 5, 0);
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

        JLabel lblMultInstructions = new JLabel("Hold control/shift and click to select more than one option in lists.");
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

        listCities = new JList<String>(new Vector<String>(EnumHelpers.getValuesAsStringList(City.class)));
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

        listReportDates = new JList<String>(new Vector<String>(ReportDatesGenerator.getCurrentReportDates()));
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

        cbUtilityType = new JComboBox<UtilityType>();
        cbUtilityType.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                var layout = (CardLayout) usagePanel.getLayout();
                layout.show(usagePanel, cbUtilityType.getModel().getSelectedItem().toString());
            }
        });
        cbUtilityType.setModel(new DefaultComboBoxModel<UtilityType>(UtilityType.values()));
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

        listRateTypes = new JList<String>(new Vector<String>(EnumHelpers.getValuesAsStringList(RateType.class)));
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

        // NEW UI rows (4 components each keeps GridLayout aligned)
        JLabel lblNetServicePeakLoad = new JLabel("Net Service Peak Load (kW)");
        electricUsagePane.add(lblNetServicePeakLoad);

        txtNetServicePeakLoadElectric = new JTextField();
        electricUsagePane.add(txtNetServicePeakLoadElectric);
        txtNetServicePeakLoadElectric.setColumns(10);

        JLabel lblChoiceRateOverride = new JLabel("Choice Rate per kWh Override");
        electricUsagePane.add(lblChoiceRateOverride);

        txtChoiceRatePerKwhOverride = new JTextField();
        electricUsagePane.add(txtChoiceRatePerKwhOverride);
        txtChoiceRatePerKwhOverride.setColumns(10);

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

        cbUnitsGas = new JComboBox();
        cbUnitsGas.setModel(new DefaultComboBoxModel(GasUsageUnits.values()));
        gasUsagePane.add(cbUnitsGas);

        JPanel bulkPanel = new JPanel();
        tabbedPane.addTab("Advanced - Bulk", null, bulkPanel, null);
        GridBagLayout gbl_bulkPanel = new GridBagLayout();
        gbl_bulkPanel.columnWidths = new int[] { 0, 241, 0 };
        gbl_bulkPanel.rowHeights = new int[] { 100, 200 };
        gbl_bulkPanel.columnWeights = new double[] { 0.0, 1.0, 1.0 };
        gbl_bulkPanel.rowWeights = new double[] { 1.0, 0.0 };
        bulkPanel.setLayout(gbl_bulkPanel);

        JLabel lblNewLabel = new JLabel("CSV File Location:");
        GridBagConstraints gbc_lblNewLabel = new GridBagConstraints();
        gbc_lblNewLabel.anchor = GridBagConstraints.EAST;
        gbc_lblNewLabel.insets = new Insets(0, 0, 5, 5);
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
                    csvFilePath.setText(chooser.getSelectedFile().getAbsolutePath());
                }
            }
        });

        csvFilePath = new JTextField();
        GridBagConstraints gbc_csvFilePath = new GridBagConstraints();
        gbc_csvFilePath.insets = new Insets(0, 0, 5, 5);
        gbc_csvFilePath.fill = GridBagConstraints.HORIZONTAL;
        gbc_csvFilePath.gridx = 1;
        gbc_csvFilePath.gridy = 0;
        bulkPanel.add(csvFilePath, gbc_csvFilePath);
        csvFilePath.setColumns(10);

        GridBagConstraints gbc_btnBrowse = new GridBagConstraints();
        gbc_btnBrowse.insets = new Insets(0, 0, 5, 0);
        gbc_btnBrowse.anchor = GridBagConstraints.WEST;
        gbc_btnBrowse.gridx = 2;
        gbc_btnBrowse.gridy = 0;
        bulkPanel.add(btnBrowse, gbc_btnBrowse);

        progressBar = new JProgressBar();
        GridBagConstraints gbc_progressBar = new GridBagConstraints();
        gbc_progressBar.fill = GridBagConstraints.HORIZONTAL;
        gbc_progressBar.insets = new Insets(0, 0, 5, 5);
        gbc_progressBar.gridwidth = 2;
        gbc_progressBar.gridx = 0;
        gbc_progressBar.gridy = 1;
        bulkPanel.add(progressBar, gbc_progressBar);

        lblNumRows = new JLabel("New label");
        GridBagConstraints gbc_lblNumRows = new GridBagConstraints();
        gbc_lblNumRows.anchor = GridBagConstraints.WEST;
        gbc_lblNumRows.insets = new Insets(0, 0, 5, 0);
        gbc_lblNumRows.gridx = 2;
        gbc_lblNumRows.gridy = 1;
        bulkPanel.add(lblNumRows, gbc_lblNumRows);

        JPanel panel = new JPanel();
        GridBagConstraints gbc_panel = new GridBagConstraints();
        gbc_panel.fill = GridBagConstraints.BOTH;
        gbc_panel.gridx = 0;
        gbc_panel.gridy = 1;
        frmPucoDataScraper.getContentPane().add(panel, gbc_panel);

        JButton btnNewButton = new JButton("Scrape PUCO");
        btnNewButton.addActionListener(new ScrapePucoActionListener(() -> getEntryType(), getUtilityType(), this,
                () -> getCsvFilePath()));
        panel.add(btnNewButton);
    }
}