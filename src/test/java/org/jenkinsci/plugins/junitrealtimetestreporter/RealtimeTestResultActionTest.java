package org.jenkinsci.plugins.junitrealtimetestreporter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import hudson.FilePath;
import hudson.Launcher;
import hudson.model.AbstractBuild;
import hudson.model.BuildListener;
import hudson.model.FreeStyleBuild;
import hudson.model.FreeStyleProject;
import hudson.tasks.junit.JUnitResultArchiver;
import hudson.tasks.junit.TestResultAction;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.TestBuilder;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class RealtimeTestResultActionTest {

    @Test
    void expandsBuildNumberInReportGlob(JenkinsRule jenkins) throws Exception {
        FreeStyleProject project = jenkins.createFreeStyleProject();
        project.addProperty(new PerJobConfiguration());
        project.getPublishersList().add(new JUnitResultArchiver("${BUILD_NUMBER}/reports/*.xml"));
        project.getBuildersList().add(new TestBuilder() {
            @Override
            public boolean perform(AbstractBuild<?, ?> build, Launcher launcher, BuildListener listener)
                    throws InterruptedException, IOException {
                FilePath report = build.getWorkspace().child(build.getNumber() + "/reports/TEST-example.xml");
                report.write("""
                        <testsuite name="example" tests="1">
                          <testcase classname="example" name="passes"/>
                        </testsuite>
                        """, "UTF-8");
                RealtimeTestResultAction realtime = build.getAction(RealtimeTestResultAction.class);
                assertNotNull(realtime);
                assertEquals(1, realtime.getTotalCount());
                return true;
            }
        });

        FreeStyleBuild build = jenkins.buildAndAssertSuccess(project);
        assertEquals(1, build.getAction(TestResultAction.class).getTotalCount());
    }
}
