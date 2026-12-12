/* Created on Dec 3, 2026 */
package de.bernd_michaely.gradle.svn;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.as;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.InstanceOfAssertFactories.INTEGER;

/**
 * SvnRevisionInfo Test.
 *
 * @author Bernd Michaely (info@bernd-michaely.de)
 */
public class SvnRevisionInfoTest
{
	@Test
	public void test_wcr_01()
	{
		System.out.println("· SvnRevisionInfoTest::test_wcr_01");
		assertThat(new SvnRevisionInfo("1", "", ""))
			.returns("r.1", SvnRevisionInfo::getSemanticVersionBuildIdentifier)
			.returns(false, SvnRevisionInfo::isValidHeadRevision)
			.extracting(SvnRevisionInfo::headRevisionAsInt, as(INTEGER)).isNegative();
	}

	@Test
	public void test_wcr_02()
	{
		System.out.println("· SvnRevisionInfoTest::test_wcr_02");
		assertThat(new SvnRevisionInfo("123M", "", ""))
			.returns("r.123.M", SvnRevisionInfo::getSemanticVersionBuildIdentifier)
			.returns(false, SvnRevisionInfo::isValidHeadRevision)
			.extracting(SvnRevisionInfo::headRevisionAsInt, as(INTEGER)).isNegative();
	}

	@Test
	public void test_wcr_03()
	{
		System.out.println("· SvnRevisionInfoTest::test_wcr_03");
		assertThat(new SvnRevisionInfo("4123:4168", "", ""))
			.returns("r.4123.4168", SvnRevisionInfo::getSemanticVersionBuildIdentifier)
			.returns(false, SvnRevisionInfo::isValidHeadRevision)
			.extracting(SvnRevisionInfo::headRevisionAsInt, as(INTEGER)).isNegative();
	}

	@Test
	public void test_wcr_04()
	{
		System.out.println("· SvnRevisionInfoTest::test_wcr_04");
		assertThat(new SvnRevisionInfo("4123:4168MS", "", ""))
			.returns("r.4123.4168.MS", SvnRevisionInfo::getSemanticVersionBuildIdentifier)
			.returns(false, SvnRevisionInfo::isValidHeadRevision)
			.extracting(SvnRevisionInfo::headRevisionAsInt, as(INTEGER)).isNegative();
	}

	@Test
	public void test_wcr_05()
	{
		System.out.println("· SvnRevisionInfoTest::test_wcr_05");
		assertThat(new SvnRevisionInfo("4123:4168MS.", "", ""))
			.returns("r.4123.4168.MS", SvnRevisionInfo::getSemanticVersionBuildIdentifier)
			.returns(false, SvnRevisionInfo::isValidHeadRevision)
			.extracting(SvnRevisionInfo::headRevisionAsInt, as(INTEGER)).isNegative();
	}

	@Test
	public void test_head_rev01()
	{
		System.out.println("· SvnRevisionInfoTest::test_head_rev01");
		assertThat(new SvnRevisionInfo("4123:4168MS", "", "1"))
			.returns("r.2", SvnRevisionInfo::getSemanticVersionBuildIdentifier)
			.returns(true, SvnRevisionInfo::isValidHeadRevision)
			.returns(1, SvnRevisionInfo::headRevisionAsInt);
	}

	@Test
	public void test_head_rev02()
	{
		System.out.println("· SvnRevisionInfoTest::test_head_rev02");
		assertThat(new SvnRevisionInfo("4123:4168MS", "", "1234"))
			.returns("r.1235", SvnRevisionInfo::getSemanticVersionBuildIdentifier)
			.returns(true, SvnRevisionInfo::isValidHeadRevision)
			.returns(1234, SvnRevisionInfo::headRevisionAsInt);
	}
}
