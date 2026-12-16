/*
 * Copyright 2023 Uppsala University Library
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
package se.uu.ub.cora.binaryconverter.openjpeg;

import se.uu.ub.cora.binaryconverter.openjpeg.adapter.OpjCommand;
import se.uu.ub.cora.binaryconverter.openjpeg.adapter.OpjParameters;
import se.uu.ub.cora.testutils.mcr.MethodCallRecorder;
import se.uu.ub.cora.testutils.mrv.MethodReturnValues;

public class OpjCommandSpy implements OpjCommand {
	public MethodCallRecorder MCR = new MethodCallRecorder();
	public MethodReturnValues MRV = new MethodReturnValues();

	public boolean createOutputFile = true;

	public OpjCommandSpy() {
		MCR.useMRV(MRV);
	}

	@Override
	public void compress(OpjParameters parameters) {
		MCR.addCall("parameters", parameters);

	}

	@Override
	public void decompress(OpjParameters parameters) {
		MCR.addCall("parameters", parameters);
	}

	@Override
	public void copyIccProfile(OpjParameters parameters) {
		MCR.addCall("parameters", parameters);
	}

}
