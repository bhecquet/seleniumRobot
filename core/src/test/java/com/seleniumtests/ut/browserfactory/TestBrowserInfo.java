/**
 * Orignal work: Copyright 2015 www.seleniumtests.com
 * Modified work: Copyright 2016 www.infotel.com
 * 				Copyright 2017-2019 B.Hecquet
 * <p>
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * 	http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.seleniumtests.ut.browserfactory;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.apache.commons.lang3.SystemUtils;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.openqa.selenium.Platform;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.seleniumtests.MockitoTest;
import com.seleniumtests.browserfactory.BrowserInfo;
import com.seleniumtests.customexception.ConfigurationException;
import com.seleniumtests.driver.BrowserType;
import com.seleniumtests.util.osutility.OSUtility;

public class TestBrowserInfo extends MockitoTest {
	
	@Mock
	private Stream<Path> streamPaths;

	@Test(groups={"ut"})
	public void getDriverFiles() {
		Assert.assertFalse(new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false).getDriverFiles().isEmpty());
	}
	
	/**
	 * Test that if a wrong version format is provided (parsable as float), returned version is 0.0
	 * Else, version is not touched
	 */
	@Test(groups= {"ut"})
	public void testWrongVersion() {
		BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58.alpha", null, true, false);
		Assert.assertEquals(bi.getVersion(), "0.0");
	}
	
	@Test(groups= {"ut"})
	public void testToString() {
		BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58", "/usr/bin/chrome", false, false);
		Assert.assertEquals(bi.toString(), "CHROME v58 [/usr/bin/chrome]");
	}
	
	/**
	 * Test that if a non existent path is provided, error is raised
	 */
	@Test(groups= {"ut"}, expectedExceptions=ConfigurationException.class)
	public void testWrongPath() {
		new BrowserInfo(BrowserType.CHROME, "58", "/home/tu/browser/chrome", true, false);
	}

	@Test(groups={"ut"})
	public void testFirefoxVersion() {
		List<String> driverList = List.of("geckodriver");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.FIREFOX, "57.1", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		Assert.assertEquals(bInfo.getDriverFileName(false), "geckodriver");
	}

	@Test(groups={"ut"})
	public void testFirefoxVersionDownloaded() {
		List<String> driverList = List.of("geckodriver");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.FIREFOX, "57.1", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		Assert.assertEquals(bInfo.getDriverFileName(true), "");
	}

	@Test(groups={"ut"})
	public void testEdgeVersion() {
		if (SystemUtils.IS_OS_WINDOWS) {
			BrowserInfo bInfo = new BrowserInfo(BrowserType.EDGE, "156.0", null, true, false);
			Assert.assertEquals(bInfo.getDriverFileName(false), "edgedriver_156.0_edge-156-157");
		}
	}

	@Test(groups={"ut"})
	public void testEdgeVersionDownloaded() {
		if (SystemUtils.IS_OS_WINDOWS) {
			BrowserInfo bInfo = new BrowserInfo(BrowserType.EDGE, "156.0", null, true, false);
			Assert.assertEquals(bInfo.getDriverFileName(true), "");
		}
	}
	
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testDriverDoesNotExist() {
		BrowserInfo bInfo = new BrowserInfo(BrowserType.EDGE, "10", null, true, false);
		bInfo.getDriverFileName(false);
	}
	
	/**
	 * Check we take the highest driver version matching this chrome version
	 */
	@Test(groups={"ut"})
	public void testChromeVersionHighestDriverVersion() {

		List<String> driverList = Arrays.asList("chromedriver_2.28_chrome-55-57_android_7.0.exe", "chromedriver_2.29_chrome-56-58_android_7.0.exe", "chromedriver_2.31_chrome-58-60.exe");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		Assert.assertEquals(bInfo.getDriverFileName(false), "chromedriver_2.31_chrome-58-60");
	}
	
	/**
	 * Check we take the highest driver version matching this chrome version
	 */
	@Test(groups={"ut"})
	public void testGetFilesFromList() {

		try {
			List<String> driverList = Arrays.asList("chromedriver_2.28_chrome-55-57_android_7.0.exe", "chromedriver_2.29_chrome-56-58_android_7.0.exe", "chromedriver_2.31_chrome-58-60.exe");
			BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false));
			BrowserInfo.setDriverList(driverList);
			doNothing().when(bInfo).checkResourceExists();

			Assert.assertEquals(bInfo.getDriverFileName(false), "chromedriver_2.31_chrome-58-60");
		} finally {
			BrowserInfo.setDriverList(null);
		}
	}
	
	/**
	 * Check we can discover version inside a range of versions
	 */
	@Test(groups={"ut"})
	public void testChromeVersionMiddleRange() {
		List<String> driverList = Arrays.asList("chromedriver_2.28_chrome-55-57_android_7.0", "chromedriver_2.29_chrome-56-58_android_7.0", "chromedriver_2.31_chrome-58-60");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "57.1", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		Assert.assertEquals(bInfo.getDriverFileName(false), "chromedriver_2.29_chrome-56-58_android_7.0");
	}
	
	/**
	 * Check that an error is raised when no driver matches a lower browser version
	 */
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testChromeVersionNotFound() {
		List<String> driverList = Arrays.asList("chromedriver_2.28_chrome-55-57_android_7.0", "chromedriver_2.29_chrome-56-58_android_7.0", "chromedriver_2.31_chrome-58-60");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "1.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		bInfo.getDriverFileName(false);
	}

	@Test(groups={"ut"})
	public void testChromeVersionDownloaded() {
		List<String> driverList = Arrays.asList("chromedriver_2.28_chrome-55-57_android_7.0", "chromedriver_2.29_chrome-56-58_android_7.0", "chromedriver_2.31_chrome-58-60");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "57.1", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		Assert.assertEquals(bInfo.getDriverFileName(true), "");
	}
	
	/**
	 * Check that no error is raised if browser version is higher than available version
	 * an error message should be displayed
	 */
	@Test(groups={"ut"})
	public void testChromeVersionHigherThanDriverVersion() {
		List<String> driverList = Arrays.asList("chromedriver_2.28_chrome-55-57_android_7.0", "chromedriver_2.29_chrome-56-58_android_7.0", "chromedriver_2.31_chrome-58-60");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "70.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		Assert.assertEquals(bInfo.getDriverFileName(false), "chromedriver_2.31_chrome-58-60");
	}
	
	/**
	 * Error should be raised when no driver is found
	 */
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testChromeVersionNoDriver() {
		List<String> driverList = List.of("chromedriver_2.20_android-6.0");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "70.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		bInfo.getDriverFileName(false);
	}
	
	/**
	 * Error should be raised when file pattern is not correct
	 */
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testChromeVersionBadPattern() {
		List<String> driverList = List.of("chromedriver_2.20_chrome-55.0-57.0");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "55.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		bInfo.getDriverFileName(false);
	}

	
	/**
	 * Check we take the exact driver version matching this android browser version
	 */
	@Test(groups={"ut"})
	public void testAndroidVersionExactMatch() {

		List<String> driverList = Arrays.asList("chromedriver_2.20_chrome-55-57_android-6.0.exe", "chromedriver_2.29_chrome-56-58_android-7.0", "chromedriver_2.31_chrome-58-60");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.BROWSER, "6.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		Assert.assertEquals(bInfo.getDriverFileName(false), "chromedriver_2.20_chrome-55-57_android-6.0");
	}
	
	/**
	 * Check that if file name does not respect the pattern, file is rejected
	 */
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testAndroidVersionWrongPattern()  {
		
		List<String> driverList = List.of("chromedriver_2.20_chrome-55-57_android-6");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.BROWSER, "6.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		bInfo.getDriverFileName(false);
	}
	
	/**
	 * Error raised if no version matches
	 */
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testAndroidVersionNoMatch() {
		
		List<String> driverList = Arrays.asList("chromedriver_2.20_chrome-55-57_android-6.0", "chromedriver_2.29_chrome-56-58_android-7.0", "chromedriver_2.31_chrome-58-60");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.BROWSER, "5.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		bInfo.getDriverFileName(false);
	}

	/**
	 * Check that we get the driver list if driver artifact is installed for the right OS
	 */
	@Test(groups={"ut"})
	public void testGetDriverFilesWithInstalledArtifact() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);

			String[] driversFiles = {"windows/chromedriver_2.20_chrome-55-57_android-6.0.exe", "windows/chromedriver_2.29_chrome-56-58_android-7.0.exe", "windows/chromedriver_2.31_chrome-58-60.exe"};

			BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "55.0", null, true, false));
			when(bInfo.getDriverListFromJarResources( "driver-list-windows.txt")).thenReturn(driversFiles);

			Assert.assertEquals(bInfo.getDriverFiles().size(), 3);
		}
	}
	
	/**
	 * If artifact is not installed, getDriverListFromJarResources raises NullPointerException
	 */
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testGetDriverFilesWithNotInstalledArtifact() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);

			BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "55.0", null, true, false));
			when(bInfo.getDriverListFromJarResources("driver-list-windows.txt")).thenThrow(NullPointerException.class);

			Assert.assertEquals(bInfo.getDriverFiles().size(), 3);
		}
	}
	
	/**
	 * Check we filter drivers by OS
	 */
	@Test(groups={"ut"})
	public void testGetDriverFilesWithInstalledArtifactForOtherOS() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.LINUX);

			String[] driversFiles = {"windows/chromedriver_2.20_chrome-55-57_android-6.0.exe", "windows/chromedriver_2.29_chrome-56-58_android-7.0.exe", "windows/chromedriver_2.31_chrome-58-60.exe"};

			BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.CHROME, "55.0", null, true, false));
			when(bInfo.getDriverListFromJarResources("driver-list-linux.txt")).thenReturn(driversFiles);

			Assert.assertEquals(bInfo.getDriverFiles().size(), 0);
		}
	}
	
	/**
	 * Error raised if no driver file exists
	 */
	@Test(groups={"ut"}, expectedExceptions=ConfigurationException.class)
	public void testAndroidVersionNoDriver() {
		
		List<String> driverList = List.of("chromedriver_2.31_chrome-58-60");
		BrowserInfo bInfo = spy(new BrowserInfo(BrowserType.BROWSER, "5.0", null, true, false));
		when(bInfo.getDriverFiles()).thenReturn(driverList);
		doNothing().when(bInfo).checkResourceExists();

		bInfo.getDriverFileName(false);
	}
	
	@Test(groups= {"ut"})
	public void testHighestDriverVersion() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", null, true, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
		
		BrowserInfo highestBi = BrowserInfo.getHighestDriverVersion(Arrays.asList(bi1, bi2));
		Assert.assertEquals(highestBi, bi2);
	}
	
	@Test(groups= {"ut"})
	public void testHighestDriverVersionNullBrowserInfo() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", null, true, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
		
		BrowserInfo highestBi = BrowserInfo.getHighestDriverVersion(Arrays.asList(bi1, null, bi2));
		Assert.assertEquals(highestBi, bi2);
	}
	
	@Test(groups= {"ut"})
	public void testGetInfoFromVersion() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", null, true, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
		
		BrowserInfo biFromVersion = BrowserInfo.getInfoFromVersion("58.0", Arrays.asList(bi1, bi2));
		Assert.assertEquals(biFromVersion, bi2);
	}
	
	@Test(groups= {"ut"})
	public void testGetInfoFromVersionNullInfo() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", null, true, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
		
		BrowserInfo biFromVersion = BrowserInfo.getInfoFromVersion("58.0", Arrays.asList(bi1, null, bi2));
		Assert.assertEquals(biFromVersion, bi2);
	}
	
	@Test(groups= {"ut"}, expectedExceptions=ConfigurationException.class)
	public void testGetInfoFromNonExistentVersion() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", null, true, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
		
		BrowserInfo.getInfoFromVersion("57.0", Arrays.asList(bi1, bi2));
	}
	
	@Test(groups= {"ut"})
	public void testGetInfoFromPath() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", "/home/tu/chrome", false, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", "/home/tu/chrome2", false, false);
		
		BrowserInfo biFromVersion = BrowserInfo.getInfoFromBinary("/home/tu/chrome2", Arrays.asList(bi1, bi2));
		Assert.assertEquals(biFromVersion, bi2);
	}
	
	@Test(groups= {"ut"})
	public void testGetInfoFromPathNullInfo() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", "/home/tu/chrome", false, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", "/home/tu/chrome2", false, false);
		
		BrowserInfo biFromVersion = BrowserInfo.getInfoFromBinary("/home/tu/chrome2", Arrays.asList(bi1, null, bi2));
		Assert.assertEquals(biFromVersion, bi2);
	}
	
	@Test(groups= {"ut"}, expectedExceptions=ConfigurationException.class)
	public void testGetInfoFromNonExistentPath() {
		BrowserInfo bi1 = new BrowserInfo(BrowserType.CHROME, "48.0", "/home/tu/chrome", false, false);
		BrowserInfo bi2 = new BrowserInfo(BrowserType.CHROME, "58.0", "/home/tu/chrome2", false, false);
		
		BrowserInfo.getInfoFromBinary("/home/tu/chrome3", Arrays.asList(bi1, bi2));
	}
	
	@Test(groups={"ut"})
	public void testGetDefaultEdgeWindowsProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);

			BrowserInfo bi = new BrowserInfo(BrowserType.EDGE, "90.0", null, true, false);
			Assert.assertTrue(bi.getDefaultProfilePath().replace("\\", "/").matches("C:/Users/.*?/AppData/Local/Microsoft/Edge/User Data"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultEdgeBetaWindowsProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);

			BrowserInfo bi = new BrowserInfo(BrowserType.EDGE, "90.0", null, true, true);
			Assert.assertTrue(bi.getDefaultProfilePath().replace("\\", "/").matches("C:/Users/.*?/AppData/Local/Microsoft/Edge Beta/User Data"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultEdgeLinuxProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.LINUX);

			BrowserInfo bi = new BrowserInfo(BrowserType.EDGE, "90.0", null, true, false);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/home/.*?/.config/edge"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultEdgeBetaLinuxProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.LINUX);

			BrowserInfo bi = new BrowserInfo(BrowserType.EDGE, "90.0", null, true, true);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/home/.*?/.config/edge-beta"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultEdgeMacProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.MAC);

			BrowserInfo bi = new BrowserInfo(BrowserType.EDGE, "90.0", null, true, false);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/Users/.*?/Library/Application Support/Microsoft/Edge"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultEdgeBetaMacProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.MAC);

			BrowserInfo bi = new BrowserInfo(BrowserType.EDGE, "90.0", null, true, true);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/Users/.*?/Library/Application Support/Microsoft/Edge Beta"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultChromeWindowsProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);

			BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
			Assert.assertTrue(bi.getDefaultProfilePath().replace("\\", "/").matches("C:/Users/.*?/AppData/Local/Google/Chrome/User Data"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultChromeBetaWindowsProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);

			BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, true);
			Assert.assertTrue(bi.getDefaultProfilePath().replace("\\", "/").matches("C:/Users/.*?/AppData/Local/Google/Chrome Beta/User Data"));
		}
	}
	
	
	@Test(groups={"ut"})
	public void testGetDefaultChromeLinuxProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.LINUX);

			BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/home/.*?/.config/google-chrome"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultChromeBetaLinuxProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.LINUX);

			BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, true);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/home/.*?/.config/google-chrome-beta"));
		}
	}
	
	@Test(groups={"ut"})
	public void testGetDefaultChromeMacProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.MAC);

			BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, false);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/Users/.*?/Library/Application Support/Google/Chrome"));
		}
	}

	@Test(groups={"ut"})
	public void testGetDefaultChromeBetaMacProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.MAC);

			BrowserInfo bi = new BrowserInfo(BrowserType.CHROME, "58.0", null, true, true);
			Assert.assertTrue(bi.getDefaultProfilePath().matches("/Users/.*?/Library/Application Support/Google/Chrome Beta"));
		}
	}
	
	@Test(groups={"ut"})
	public void testGetDefaultFirefoxWindowsProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class)) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);

			BrowserInfo bi = new BrowserInfo(BrowserType.FIREFOX, "58.0", null, true, false);
			Assert.assertTrue(bi.getDefaultProfilePath().replace("\\", "/").matches("C:/Users/.*?/AppData/Roaming/Mozilla/Firefox/Profiles/.*\\.default"));
		}
	}
	
	@Test(groups={"ut"})
	public void testGetDefaultFirefoxLinuxProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class);
			MockedStatic<Files> mockedFiles = mockStatic(Files.class)
		) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.LINUX);
			mockedFiles.when(() -> Files.list(any(Path.class))).thenReturn(streamPaths);
			when(streamPaths.filter(any(Predicate.class))).thenReturn(streamPaths);
			when(streamPaths.toList()).thenReturn(Collections.singletonList(Paths.get("/home/user/.mozilla/firefox")));

			BrowserInfo bi = new BrowserInfo(BrowserType.FIREFOX, "58.0", null, true, false);

			Assert.assertEquals(bi.getDefaultProfilePath().replace("\\", "/"), "/home/user/.mozilla/firefox");
		}
	}
	
	@Test(groups={"ut"})
	public void testGetDefaultFirefoxMacProfile() {
		try (MockedStatic<OSUtility> mockedOsUtility = mockStatic(OSUtility.class);
			 MockedStatic<Files> mockedFiles = mockStatic(Files.class)
		) {
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.WINDOWS);
			mockedOsUtility.when(OSUtility::getCurrentPlatorm).thenReturn(Platform.MAC);
			mockedFiles.when(() -> Files.list(any(Path.class))).thenReturn(streamPaths);
			when(streamPaths.filter(any(Predicate.class))).thenReturn(streamPaths);
			when(streamPaths.toList()).thenReturn(Collections.singletonList(Paths.get("/Users/user/Library/Application Support/Firefox/Profiles/")));

			BrowserInfo bi = new BrowserInfo(BrowserType.FIREFOX, "58.0", null, true, false);

			Assert.assertEquals(bi.getDefaultProfilePath().replace("\\", "/"), "/Users/user/Library/Application Support/Firefox/Profiles");
		}
	}

}
