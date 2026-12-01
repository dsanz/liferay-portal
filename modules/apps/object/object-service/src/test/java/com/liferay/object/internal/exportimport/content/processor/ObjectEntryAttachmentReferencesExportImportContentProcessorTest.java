/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.internal.exportimport.content.processor;

import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.service.GroupLocalService;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.HashMapBuilder;
import com.liferay.portal.kernel.util.URLCodec;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

import org.mockito.Mockito;

/**
 * @author Daniel Sanz
 */
public class ObjectEntryAttachmentReferencesExportImportContentProcessorTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() {
		ReflectionTestUtil.setFieldValue(
			_objectEntryAttachmentReferencesExportImportContentProcessor,
			"_groupLocalService", _groupLocalService);

		Mockito.when(
			_portletDataContext.getCompanyId()
		).thenReturn(
			_COMPANY_ID
		);
	}

	@Test
	public void testReplaceExportContentReferences() {
		long groupId = RandomTestUtil.randomLong();

		Group group = Mockito.mock(Group.class);

		Mockito.when(
			group.getGroupId()
		).thenReturn(
			groupId
		);

		String groupExternalReferenceCode = RandomTestUtil.randomString();

		Mockito.when(
			_groupLocalService.fetchGroupByExternalReferenceCode(
				groupExternalReferenceCode, _COMPANY_ID)
		).thenReturn(
			group
		);

		String missingGroupExternalReferenceCode =
			RandomTestUtil.randomString();
		String reference = StringBundler.concat(
			"[$object-entry-attachment-group=", groupId, ",",
			groupExternalReferenceCode, "$]");

		Assert.assertEquals(
			StringBundler.concat(
				"<a href=\"/documents/1?groupExternalReferenceCode=", reference,
				"&download=true\">a</a><a href=\"/documents/2?download=true",
				"&amp;groupExternalReferenceCode=", reference,
				"\">b</a><a href=\"/documents/3?",
				"groupExternalReferenceCode=",
				missingGroupExternalReferenceCode,
				"\">c</a><p>groupExternalReferenceCode=",
				groupExternalReferenceCode, "</p>"),
			_objectEntryAttachmentReferencesExportImportContentProcessor.
				replaceExportContentReferences(
					StringBundler.concat(
						"<a href=\"/documents/1?groupExternalReferenceCode=",
						groupExternalReferenceCode,
						"&download=true\">a</a><a href=\"/documents/2?",
						"download=true&amp;groupExternalReferenceCode=",
						groupExternalReferenceCode,
						"\">b</a><a href=\"/documents/3?",
						"groupExternalReferenceCode=",
						missingGroupExternalReferenceCode,
						"\">c</a><p>groupExternalReferenceCode=",
						groupExternalReferenceCode, "</p>"),
					_portletDataContext));
	}

	@Test
	public void testReplaceImportContentReferences() {
		long newGroupId = RandomTestUtil.randomLong();
		long oldGroupId = RandomTestUtil.randomLong();

		Mockito.when(
			(Object)_portletDataContext.getNewPrimaryKeysMap(Group.class)
		).thenReturn(
			HashMapBuilder.put(
				oldGroupId, newGroupId
			).build()
		);

		String newGroupExternalReferenceCode = StringBundler.concat(
			RandomTestUtil.randomString(), " ", RandomTestUtil.randomString());

		Group newGroup = Mockito.mock(Group.class);

		Mockito.when(
			newGroup.getExternalReferenceCode()
		).thenReturn(
			newGroupExternalReferenceCode
		);

		Mockito.when(
			_groupLocalService.fetchGroup(newGroupId)
		).thenReturn(
			newGroup
		);

		String oldGroupExternalReferenceCode = RandomTestUtil.randomString();
		String renamedGroupExternalReferenceCode =
			RandomTestUtil.randomString();

		Mockito.when(
			(Object)_portletDataContext.getNewPrimaryKeysMap(
				Group.class + ".externalReferenceCode")
		).thenReturn(
			HashMapBuilder.put(
				oldGroupExternalReferenceCode, renamedGroupExternalReferenceCode
			).build()
		);

		Group renamedGroup = Mockito.mock(Group.class);

		Mockito.when(
			renamedGroup.getExternalReferenceCode()
		).thenReturn(
			renamedGroupExternalReferenceCode
		);

		Mockito.when(
			_groupLocalService.fetchGroupByExternalReferenceCode(
				renamedGroupExternalReferenceCode, _COMPANY_ID)
		).thenReturn(
			renamedGroup
		);

		String missingGroupExternalReferenceCode =
			RandomTestUtil.randomString();

		Assert.assertEquals(
			StringBundler.concat(
				"<a href=\"/documents/1?groupExternalReferenceCode=",
				URLCodec.encodeURL(newGroupExternalReferenceCode),
				"\">a</a><a href=\"/documents/2?groupExternalReferenceCode=",
				renamedGroupExternalReferenceCode,
				"\">b</a><a href=\"/documents/3?groupExternalReferenceCode=",
				missingGroupExternalReferenceCode, "\">c</a>"),
			_objectEntryAttachmentReferencesExportImportContentProcessor.
				replaceImportContentReferences(
					StringBundler.concat(
						"<a href=\"/documents/1?groupExternalReferenceCode=",
						"[$object-entry-attachment-group=", oldGroupId, ",",
						RandomTestUtil.randomString(), "$]\">a</a>",
						"<a href=\"/documents/2?groupExternalReferenceCode=",
						"[$object-entry-attachment-group=",
						RandomTestUtil.randomLong(), ",",
						oldGroupExternalReferenceCode, "$]\">b</a>",
						"<a href=\"/documents/3?groupExternalReferenceCode=",
						"[$object-entry-attachment-group=",
						RandomTestUtil.randomLong(), ",",
						missingGroupExternalReferenceCode, "$]\">c</a>"),
					_portletDataContext));
	}

	private static final long _COMPANY_ID = RandomTestUtil.randomLong();

	private final GroupLocalService _groupLocalService = Mockito.mock(
		GroupLocalService.class);
	private final ObjectEntryAttachmentReferencesExportImportContentProcessor
		_objectEntryAttachmentReferencesExportImportContentProcessor =
			new ObjectEntryAttachmentReferencesExportImportContentProcessor();
	private final PortletDataContext _portletDataContext = Mockito.mock(
		PortletDataContext.class);

}