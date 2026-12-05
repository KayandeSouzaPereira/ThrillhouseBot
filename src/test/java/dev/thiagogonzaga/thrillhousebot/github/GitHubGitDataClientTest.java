/*
 * Copyright 2026 Thiago Gonzaga
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package dev.thiagogonzaga.thrillhousebot.github;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import jakarta.ws.rs.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class GitHubGitDataClientTest {

  @Test
  void deletesTheNamedBranchInsideTheBotsNamespace() {
    var client = mock(GitHubGitDataClient.class);
    doCallRealMethod()
        .when(client)
        .deleteBotBranch(anyString(), anyString(), anyString(), anyString(), anyString());

    client.deleteBotBranch("token t", "json", "o", "r", "fix-7-555-abcdef0");

    verify(client).deleteBotBranchOnce("token t", "json", "o", "r", "fix-7-555-abcdef0");
  }

  /** The delete call's path is fixed to the bot's namespace; only the last segment varies. */
  @Test
  void theDeleteCallsPathStaysInsideTheBotsNamespace() throws Exception {
    var method =
        GitHubGitDataClient.class.getMethod(
            "deleteBotBranchOnce",
            String.class,
            String.class,
            String.class,
            String.class,
            String.class);

    assertEquals(
        "/repos/{owner}/{repo}/git/refs/heads/"
            + GitHubGitDataClient.BOT_BRANCH_NAMESPACE
            + "{name}",
        method.getAnnotation(Path.class).value());
  }

  // Only a name of the shape the fix branch is given is sent: anything else could address a ref
  // outside the namespace once the server reads the path.
  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(
      strings = {
        " ",
        ".",
        "..",
        "../main",
        "fix-7-555-abcdef0/x",
        "fix-7-555-abcdef0\\x",
        "fix-7-555-abc%2F00",
        "main",
        "fix-7-555-ABCDEF0",
        "fix-7-555-abcdef",
        "fix-7-555-abcdef01",
        "fix-7-555-ghijklm",
        "fix-a-555-abcdef0",
        "fix-7-555-abcdef0 "
      })
  void refusesANameThatIsNotAFixBranchsWithoutACall(String name) {
    var client = mock(GitHubGitDataClient.class);
    doCallRealMethod().when(client).deleteBotBranch(any(), any(), any(), any(), any());

    assertThrows(
        IllegalArgumentException.class,
        () -> client.deleteBotBranch("token t", "json", "o", "r", name));

    verify(client, never()).deleteBotBranchOnce(any(), any(), any(), any(), any());
  }
}
