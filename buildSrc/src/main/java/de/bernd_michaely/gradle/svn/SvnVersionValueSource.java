/*
 * Copyright (C) 2024 Bernd Michaely (info@bernd-michaely.de)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package de.bernd_michaely.gradle.svn;

import java.io.ByteArrayOutputStream;
import javax.inject.Inject;
import org.gradle.api.provider.ValueSource;
import org.gradle.api.provider.ValueSourceParameters;
import org.gradle.process.ExecOperations;
import org.gradle.process.ExecResult;
import org.gradle.process.ExecSpec;

import static java.util.Objects.requireNonNullElse;

/**
 * ValueSource to obtain a Subversion revision. Gets the Subversion remote URL
 * from the working copy (if any) and retrieves the HEAD revision from the
 * server. If the server cannot be reached, falls back to reading the local
 * working copy revision. Returns an empty String on error.
 *
 * @author Bernd Michaely (info@bernd-michaely.de)
 */
public abstract class SvnVersionValueSource
	implements ValueSource<SvnRevisionInfo, ValueSourceParameters.None>
{
	private final ExecOperations execOperations;

	@Inject
	public SvnVersionValueSource(ExecOperations execOperations)
	{
		this.execOperations = execOperations;
	}

	/**
	 * Execute the given system command.
	 *
	 * @param args the given command line arguments
	 * @return the commands output or {@code null}, if the command returns an
	 *         error
	 */
	private String runCommand(String... args)
	{
		final var outputStream = new ByteArrayOutputStream();
		final ExecResult result = execOperations.exec((ExecSpec spec) ->
		{
			spec.setIgnoreExitValue(true);
			spec.setCommandLine((Object[]) args);
			spec.setStandardOutput(outputStream);
		});
		final boolean success = result.getExitValue() == 0;
		return success ? outputStream.toString().trim() : null;
	}

	private static final String CMD = "svn";
	private static final String CMD_V = "svnversion";
	private static final String INFO = "info";
	private static final String SHOW_ITEM = "--show-item";
	private static final String REPOS_ROOT_URL = "repos-root-url";
	private static final String REVISION = "revision";
	private static final String NO_NEWLINE = "--no-newline";

	@Override
	public SvnRevisionInfo obtain()
	{
		// get SVN remote URL from working copy:
		final String remoteUrl = runCommand(CMD, INFO, SHOW_ITEM, REPOS_ROOT_URL, NO_NEWLINE);
		// get HEAD revision from server, if URL available:
		final String headRevision = (remoteUrl != null) ?
			runCommand(CMD, INFO, SHOW_ITEM, REVISION, remoteUrl, NO_NEWLINE) : null;
		// if HEAD revision unavailable, fall back to reading working copy revision:
		final String workingCopyRevision = (headRevision == null) ?
			runCommand(CMD_V, NO_NEWLINE) : null;
		return new SvnRevisionInfo(
			requireNonNullElse(workingCopyRevision, ""),
			requireNonNullElse(remoteUrl, ""),
			requireNonNullElse(headRevision, ""));
	}
}
