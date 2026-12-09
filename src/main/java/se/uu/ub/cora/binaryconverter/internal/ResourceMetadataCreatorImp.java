/*
 * Copyright 2023, 2025, 2026 Uppsala University Library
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
package se.uu.ub.cora.binaryconverter.internal;

import se.uu.ub.cora.binaryconverter.image.ImageData;
import se.uu.ub.cora.clientdata.ClientDataAtomic;
import se.uu.ub.cora.clientdata.ClientDataGroup;
import se.uu.ub.cora.clientdata.ClientDataProvider;
import se.uu.ub.cora.clientdata.ClientDataRecordGroup;

public class ResourceMetadataCreatorImp implements ResourceMetadataCreator {

	private static final String RECORD_INFO = "recordInfo";
	private static final String STATUS = "status";
	private static final String RESOLUTION = "resolution";
	private static final String WIDTH = "width";
	private static final String HEIGHT = "height";

	@Override
	public void updateMasterGroup(ClientDataRecordGroup recordGroup, ImageData imageData) {
		ClientDataGroup masterG = recordGroup.getFirstGroupWithNameInData("master");
		masterG.removeAllChildrenWithNameInData(HEIGHT);
		masterG.removeAllChildrenWithNameInData(WIDTH);
		masterG.removeAllChildrenWithNameInData(RESOLUTION);
		masterG.removeAllChildrenWithNameInData("noOfLayers");
		var height = createAtomic(HEIGHT, imageData.height());
		var width = createAtomic(WIDTH, imageData.width());
		var resolution = createAtomic(RESOLUTION, imageData.resolution());
		var noOfLayers = createAtomic("noOfLayers", imageData.noOfLayers());

		masterG.addChild(height);
		masterG.addChild(width);
		masterG.addChild(resolution);
		masterG.addChild(noOfLayers);
	}

	private ClientDataAtomic createAtomic(String nameInData, String value) {
		return ClientDataProvider.createAtomicUsingNameInDataAndValue(nameInData, value);
	}

	@Override
	public ClientDataGroup createMetadataForRepresentation(String pathToStream, String recordId,
			String representation, String mimeTypenIn, ImageData imageData) {
		ClientDataGroup thumbnailGroup = ClientDataProvider
				.createGroupUsingNameInData(representation);

		var id = createAtomic("resourceId", pathToStream);
		var resourceLink = ClientDataProvider
				.createResourceLinkUsingNameInDataAndTypeAndIdAndMimeType(representation, "binary",
						recordId, mimeTypenIn);
		var fileSize = createAtomic("fileSize", imageData.size());
		var mimeType = createAtomic("mimeType", mimeTypenIn);
		var height = createAtomic(HEIGHT, imageData.height());
		var width = createAtomic(WIDTH, imageData.width());

		thumbnailGroup.addChild(id);
		thumbnailGroup.addChild(resourceLink);
		thumbnailGroup.addChild(fileSize);
		thumbnailGroup.addChild(mimeType);
		thumbnailGroup.addChild(height);
		thumbnailGroup.addChild(width);

		return thumbnailGroup;
	}

	@Override
	public void setChildInRecordGroup(ClientDataGroup child, ClientDataRecordGroup recordGroup) {
		recordGroup.removeAllChildrenWithNameInData(child.getNameInData());
		recordGroup.addChild(child);
	}

	@Override
	public void setStatusInRecordGroup(String status, ClientDataRecordGroup recordGroup) {
		ClientDataGroup recordInfo = recordGroup.getFirstChildOfTypeAndName(ClientDataGroup.class,
				RECORD_INFO);
		recordInfo.removeAllChildrenWithNameInData(STATUS);
		ClientDataAtomic statusUploaded = createAtomic(STATUS, status);
		recordInfo.addChild(statusUploaded);
	}

	@Override
	public String getStatusFromRecordGroup(ClientDataRecordGroup recordGroup) {
		ClientDataGroup recordInfo = recordGroup.getFirstChildOfTypeAndName(ClientDataGroup.class,
				RECORD_INFO);
		return recordInfo.getFirstAtomicValueWithNameInData(STATUS);
	}

	@Override
	public void addProcessingMessageInRecordGroup(String message,
			ClientDataRecordGroup recordGroup) {
		ClientDataGroup recordInfo = recordGroup.getFirstChildOfTypeAndName(ClientDataGroup.class,
				RECORD_INFO);
		ClientDataAtomic processingMessage = ClientDataProvider
				.createAtomicUsingNameInDataAndValueAndRepeatId("processingMessage", message,
						String.valueOf(System.currentTimeMillis()));
		recordInfo.addChild(processingMessage);
	}

}