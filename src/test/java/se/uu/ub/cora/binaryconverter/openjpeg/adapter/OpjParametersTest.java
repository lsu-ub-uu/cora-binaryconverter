/*
 * Copyright 2023, 2024 Uppsala University Library
 *
 * This file is part of Cora.
 *
 *     Cora is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     Cora is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with Cora.  If not, see <http://www.gnu.org/licenses/>.
 */
package se.uu.ub.cora.binaryconverter.openjpeg.adapter;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class OpjParametersTest {

	OpjParameters params;

	@BeforeMethod
	public void beforeMethod() {
		params = new OpjParametersImp();
	}

	@Test
	public void testInputPath() {
		String path = "/some/input/path";
		params.inputPath(path);
		Assert.assertEquals(params.getInputPath(), path);
		assertOpsPresentInParamListAndInOrder("-i", path);
	}

	private void assertOpsPresentInParamListAndInOrder(String param, String value) {
		List<String> paramsList = params.getParamsList();
		int paramIndex = paramsList.indexOf(param);
		assertEquals(paramsList.get(paramIndex + 1), value);
	}

	@Test
	public void testOutputPath() {
		String path = "/some/output/Path";
		params.outputPath(path);
		Assert.assertEquals(params.getOutputPath(), path);
		assertOpsPresentInParamListAndInOrder("-o", path);
	}

	@Test
	public void testPsnrQuality() {
		params.psnrQuality(10, 20, 30, 40, 50);
		assertOpsPresentInParamListAndInOrder("-q", "10,20,30,40,50");
	}

	@Test
	public void testPsnrQualityOnlyOneValue() {
		params.psnrQuality(50);
		assertOpsPresentInParamListAndInOrder("-q", "50");
	}

	@Test
	public void testTileSize() {
		params.tileSize(1024, 1024);
		assertOpsPresentInParamListAndInOrder("-t", "1024,1024");
	}

	@Test
	public void testCompressionRatio() {
		params.compressionRatio(50, 40, 30, 20, 10);
		assertOpsPresentInParamListAndInOrder("-r", "50,40,30,20,10");
	}

	@Test
	public void testCompressionRatioOnlyOneValue() {
		params.compressionRatio(50);
		assertOpsPresentInParamListAndInOrder("-r", "50");
	}

	@Test
	public void testResolutions() {
		params.numOfResolutions(7);
		assertOpsPresentInParamListAndInOrder("-n", "7");
	}

	@Test
	public void testPrecinctSizeOnlyOneValueIsRepeatedToCreateAPair() {
		params.precinctSize(64);
		assertOpsPresentInParamListAndInOrder("-c", "[64,64]");
	}

	@Test
	public void testPrecinctSize() {
		params.precinctSize(256, 128);
		assertOpsPresentInParamListAndInOrder("-c", "[256,128]");
	}

	@Test
	public void testMultiplePrecinctSizesWithUnevenAmountOfValues() {
		params.precinctSize(256, 256, 128);
		assertOpsPresentInParamListAndInOrder("-c", "[256,256],[128,128]");
	}

	@Test
	public void testCodeBlockSize() {
		params.codeBlockSize(64, 64);
		assertOpsPresentInParamListAndInOrder("-b", "64,64");
	}

	@Test
	public void testProgressionOrder() {
		params.progressionOrder("RCLP");
		assertOpsPresentInParamListAndInOrder("-p", "RCLP");
	}

	@Test
	public void testEnableSop() {
		params.enableSop();
		assertTrue(params.getParamsList().contains("-SOP"));
	}

	@Test
	public void testEnableEph() {
		params.enableEph();
		assertTrue(params.getParamsList().contains("-EPH"));
	}

	@Test
	public void testEnablePlt() {
		params.enablePlt();
		assertTrue(params.getParamsList().contains("-PLT"));
	}

	@Test
	public void testEnableTlm() {
		params.enableTlm();
		assertTrue(params.getParamsList().contains("-TLM"));
	}

	@Test
	public void testNumberOfThreads() {
		params.numberOfThreads(4);
		assertOpsPresentInParamListAndInOrder("-threads", "4");
	}

	@Test
	public void testNumberOfThreadsUseAllCores() {
		params.numberOfThreads(0);
		assertOpsPresentInParamListAndInOrder("-threads", "ALL_CPUS");
	}

	@Test
	public void testTilePartDivider() {
		params.tilePartDivider("r");
		assertOpsPresentInParamListAndInOrder("-TP", "R");
	}

	@Test
	public void testMultipleCommands() {
		params.inputPath("/input/path");
		params.outputPath("/output/path");
		params.enableEph();
		params.codeBlockSize(64, 64);
		params.enableSop();
		params.precinctSize(256, 256);
		params.enableTlm();
		params.numOfResolutions(6);
		params.enablePlt();
		params.psnrQuality(10, 20, 30);
		params.progressionOrder("RPCL");
		params.tilePartDivider("C");
		params.numberOfThreads(8);

		assertOpsPresentInParamListAndInOrder("-i", "/input/path");
		assertOpsPresentInParamListAndInOrder("-o", "/output/path");
		assertTrue(params.getParamsList().contains("-EPH"));
		assertOpsPresentInParamListAndInOrder("-b", "64,64");
		assertTrue(params.getParamsList().contains("-SOP"));
		assertOpsPresentInParamListAndInOrder("-c", "[256,256]");
		assertTrue(params.getParamsList().contains("-TLM"));
		assertOpsPresentInParamListAndInOrder("-n", "6");
		assertTrue(params.getParamsList().contains("-PLT"));
		assertOpsPresentInParamListAndInOrder("-q", "10,20,30");
		assertOpsPresentInParamListAndInOrder("-p", "RPCL");
		assertOpsPresentInParamListAndInOrder("-threads", "8");
		assertOpsPresentInParamListAndInOrder("-TP", "C");
	}

	@Test
	public void testAddFirst() {
		params.inputPath("/input/path");
		params.outputPath("/output/path");

		assertEquals(params.getParamsList().size(), 4);

		params.opjCommand("someCommand");
		assertEquals(params.getParamsList().size(), 5);
		assertEquals(params.getParamsList().get(0), "someCommand");
	}

	@Test
	public void testIccOverwriteOriginal() {
		params.enableIccOverwriteOriginal();
		assertTrue(params.getParamsList().contains("-overwrite_original"));
	}

	@Test
	public void testIccProfile() {
		params.enableIccProfile();
		assertTrue(params.getParamsList().contains("-ICC_Profile"));
	}

	@Test
	public void testIccInputPath() {
		String path = "/some/input/path";
		params.iccInputPath(path);
		Assert.assertEquals(params.getIccInputPath(), path);
		assertOpsPresentInParamListAndInOrder("-tagsFromFile", path);
	}

	@Test
	public void testIccOutputPath() {
		String path = "/some/output/Path";
		params.iccOutputPath(path);
		Assert.assertEquals(params.getIccOutputPath(), path);
		assertTrue(params.getParamsList().contains(path));
	}

	@Test
	public void testMultipleIccCommands() {
		params.enableIccOverwriteOriginal();
		params.iccInputPath("/input/path");
		params.enableIccProfile();
		params.iccOutputPath("/output/path");

		assertTrue(params.getParamsList().contains("-overwrite_original"));
		assertOpsPresentInParamListAndInOrder("-tagsFromFile", "/input/path");
		assertTrue(params.getParamsList().contains("-ICC_Profile"));
		assertTrue(params.getParamsList().contains("/output/path"));
	}

}
