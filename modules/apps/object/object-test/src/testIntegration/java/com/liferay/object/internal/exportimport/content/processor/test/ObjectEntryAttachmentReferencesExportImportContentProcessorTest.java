/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.object.internal.exportimport.content.processor.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.exportimport.content.processor.ExportImportContentProcessor;
import com.liferay.exportimport.kernel.lar.PortletDataContext;
import com.liferay.exportimport.kernel.lar.PortletDataContextFactoryUtil;
import com.liferay.petra.string.CharPool;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.model.Group;
import com.liferay.portal.kernel.test.rule.DeleteAfterTestRun;
import com.liferay.portal.kernel.test.util.GroupTestUtil;
import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.test.util.TestPropsValues;
import com.liferay.portal.kernel.util.HttpComponentsUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.rule.Inject;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.util.Map;

import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * @author Daniel Sanz
 */
@RunWith(Arquillian.class)
public class ObjectEntryAttachmentReferencesExportImportContentProcessorTest {

	@ClassRule
	@Rule
	public static final LiferayIntegrationTestRule liferayIntegrationTestRule =
		new LiferayIntegrationTestRule();

	@Before
	public void setUp() throws Exception {
		_sourceGroup = GroupTestUtil.addGroup();
		_targetGroup = GroupTestUtil.addGroup();
	}

	@Test
	public void testReplaceImportContentReferences() throws Exception {
		PortletDataContext portletDataContext =
			PortletDataContextFactoryUtil.createPreparePortletDataContext(
				TestPropsValues.getCompanyId(), _targetGroup.getGroupId(), null,
				null);

		Map<Long, Long> groupIds =
			(Map<Long, Long>)portletDataContext.getNewPrimaryKeysMap(
				Group.class);

		groupIds.put(_sourceGroup.getGroupId(), _targetGroup.getGroupId());

		String text =
			"groupExternalReferenceCode=" + RandomTestUtil.randomString();

		Assert.assertEquals(
			_getContent(_targetGroup.getExternalReferenceCode(), text),
			_replace(
				_getContent(_sourceGroup.getExternalReferenceCode(), text),
				portletDataContext));

		String content = _getContent(RandomTestUtil.randomString(), text);

		Assert.assertEquals(content, _replace(content, portletDataContext));
	}

	private String _getContent(String groupExternalReferenceCode, String text) {
		String url = HttpComponentsUtil.addParameter(
			"/documents/" + _FILE_ENTRY_ID + "/0/file.pdf", "download", true);

		url = HttpComponentsUtil.addParameter(
			url, "groupExternalReferenceCode", groupExternalReferenceCode);
		url = HttpComponentsUtil.addParameter(
			url, "objectDefinitionExternalReferenceCode",
			_OBJECT_DEFINITION_EXTERNAL_REFERENCE_CODE);

		return StringBundler.concat(
			"<p><a href=\"",
			StringUtil.replace(url, CharPool.AMPERSAND, "&amp;"),
			"\">file.pdf</a></p><p>", text, "</p>");
	}

	private String _replace(
			String content, PortletDataContext portletDataContext)
		throws Exception {

		return _exportImportContentProcessor.replaceImportContentReferences(
			_exportImportContentProcessor.replaceExportContentReferences(
				content, portletDataContext),
			portletDataContext);
	}

	private static final long _FILE_ENTRY_ID = RandomTestUtil.randomLong();

	private static final String _OBJECT_DEFINITION_EXTERNAL_REFERENCE_CODE =
		RandomTestUtil.randomString();

	@Inject(filter = "content.processor.type=ObjectEntryAttachmentReferences")
	private ExportImportContentProcessor<String> _exportImportContentProcessor;

	@DeleteAfterTestRun
	private Group _sourceGroup;

	@DeleteAfterTestRun
	private Group _targetGroup;

}