package com.ww;

import java.awt.EventQueue;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JButton;
import java.awt.BorderLayout;
import java.awt.event.ActionListener;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.awt.event.ActionEvent;

public class MainWindow {

	private JFrame frame;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					MainWindow window = new MainWindow();
					window.frame.setVisible(true);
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
		frame = new JFrame();
		frame.setBounds(100, 100, 450, 300);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		JButton btnNewButton = new JButton("Scrape PUCO");
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
		        WebDriver driver = new ChromeDriver();
		        driver.get("https://analytics.das.ohio.gov/t/PUCPUB/views/UtilityRateSurvey/BillComponents");
	            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
	            var demand = driver.findElement(By.xpath("//*[@id=\"typein_[Parameters].[Parameter 2]\"]/span[1]/input"));
	            
	            demand.click();
	            demand.sendKeys(Keys.END);
	            
//	            try {
//					TimeUnit.SECONDS.sleep(10);
//				} catch (InterruptedException e1) {
//					// TODO Auto-generated catch block
//					e1.printStackTrace();
//				}
	            
	            driver.findElement(By.xpath("//*[@id=\"tabZoneId3\"]/div/div/div/div[1]")).click();
	            
		        driver.findElement(By.xpath("//*[@id=\"download\"]")).click();
		        driver.findElement(By.xpath("//*[@id=\"viz-viewer-toolbar-download-menu\"]/div[2]")).click();
		        driver.findElement(By.xpath("//*[@id=\"tabs-body-id\"]/div/div/div[2]/div")).click();
		        driver.findElement(By.xpath("/html/body/div[1]/div/div/div/div[2]/div[1]/div[2]/button")).click();
			}
		});
		frame.getContentPane().add(btnNewButton, BorderLayout.SOUTH);
	}

}
