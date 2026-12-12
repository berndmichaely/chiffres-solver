/* Created on Dec 3, 2026 */
package de.bernd_michaely.gradle.svn;

import java.util.regex.Pattern;

/**
 * Record to hold information about a subversion revision.
 *
 * @author Bernd Michaely (info@bernd-michaely.de)
 */
public record SvnRevisionInfo(String workingCopyRevision, String remoteUrl, String headRevision)
{
	/**
	 * Returns the HEAD revision number as int.
	 *
	 * @return the HEAD revision number as int or a negative value, if unknown
	 */
	public int headRevisionAsInt()
	{
		int result;
		try
		{
			result = Integer.parseInt(headRevision());
		}
		catch (NumberFormatException ex)
		{
			result = -1;
		}
		return result;
	}

	/**
	 * Returns true, iff the HEAD revision is valid.
	 *
	 * @return true, iff the HEAD revision is valid
	 */
	public boolean isValidHeadRevision()
	{
		return headRevisionAsInt() >= 0;
	}

	private static final String PREFIX_REVISION = "r";

	/**
	 * Returns a transformed revision version suitable for use as a semantic
	 * version build identifier.
	 *
	 * @return a semantic version build identifier
	 */
	public String getSemanticVersionBuildIdentifier()
	{
		final int headRev = headRevisionAsInt();
		if (headRev >= 0)
		{
			return PREFIX_REVISION + "." + (headRev + 1);
		}
		else
		{
			String svnRev = workingCopyRevision();
			if (svnRev.isEmpty())
			{
				return "";
			}
			else
			{
				// create valid semantic version build-nr:
				String result = PREFIX_REVISION + svnRev.replaceAll("[^0-9a-zA-Z]+", ".");
				int n = result.length();
				result = result.endsWith(".") ? result.substring(0, --n) : result;
				final var s = new StringBuilder();
				final var pattern = Pattern.compile("([a-zA-Z][0-9])|([0-9][a-zA-Z])");
				for (int i = 1; i < n; i++)
				{
					s.append(result.substring(i - 1, i));
					if (pattern.matcher(result.substring(i - 1, i + 1)).matches())
					{
						s.append('.');
					}
				}
				return s.append(result.substring(n - 1, n)).toString();
			}
		}
	}
}
