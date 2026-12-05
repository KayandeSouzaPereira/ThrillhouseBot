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

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.Test;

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
}
