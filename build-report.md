# Rapport de compilation

- Commit : 3515a979eb1cf87c02e5b3636c744138c3854fa7
- Date : 2026-12-01T19:05:28Z
- Résultat : ÉCHEC (code 1)

## Erreurs Kotlin / ressources
```
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:57:32 Unresolved reference 'formatLong'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:71:16 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:71:38 Unresolved reference 'goal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:73:25 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:73:47 Unresolved reference 'movements'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:74:19 Property delegate must have a 'getValue(Nothing?, KProperty0<ERROR CLASS: Cannot infer argument for type parameter T>)' method. None of the following functions is applicable:
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:74:22 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:74:22 Not enough information to infer type argument for 'T'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:74:36 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:74:36 Not enough information to infer type argument for 'T'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:74:79 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:74:79 Not enough information to infer type argument for 'T'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:82:38 Unresolved reference 'goal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:93:25 Unresolved reference 'goal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:94:25 Unresolved reference 'plan'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:164:56 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:164:59 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:165:39 'operator' modifier is required on 'FirNamedFunctionSymbol kotlin/compareTo' in 'compareTo'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:165:44 @Composable invocations can only happen from the context of a @Composable function
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:165:84 @Composable invocations can only happen from the context of a @Composable function
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:166:33 @Composable invocations can only happen from the context of a @Composable function
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:183:24 Unresolved reference 'moveMoney'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:198:24 Unresolved reference 'deleteGoal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalDetailScreen.kt:213:24 Unresolved reference 'deleteMovement'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:62:32 Unresolved reference 'formatLong'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:89:24 Unresolved reference 'loadGoal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:92:26 Unresolved reference 'name'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:92:42 Unresolved reference 'emoji'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:92:73 Unresolved reference 'targetCents'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:93:35 Unresolved reference 'deadline'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:93:72 Unresolved reference 'frequency'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:207:34 Unresolved reference 'formatLong'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:210:27 @Composable invocations can only happen from the context of a @Composable function
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:211:34 @Composable invocations can only happen from the context of a @Composable function
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:213:76 @Composable invocations can only happen from the context of a @Composable function
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:236:25 Unresolved reference 'goals'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:236:52 Unresolved reference 'it'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:236:76 Unresolved reference 'plan'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:248:153 Unresolved reference 'formatLong'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalEditorScreen.kt:274:28 Unresolved reference 'saveGoal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:61:32 Unresolved reference 'formatLong'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:75:15 Property delegate must have a 'getValue(Nothing?, KProperty0<ERROR CLASS: Cannot infer argument for type parameter T>)' method. None of the following functions is applicable:
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:75:18 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:75:21 Unresolved reference 'goals'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:75:27 Cannot infer type for this parameter. Specify it explicitly.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:91:46 Unresolved reference 'it'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:113:32 Unresolved reference 'goal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:115:24 Argument type mismatch: actual type is 'Int', but 'GoalItem' was expected.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:116:41 Unresolved reference 'goal'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:117:36 Assignment type mismatch: actual type is 'Pair<Int, Boolean>', but 'Pair<GoalItem, Boolean>?' was expected.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:118:39 Assignment type mismatch: actual type is 'Pair<Int, Boolean>', but 'Pair<GoalItem, Boolean>?' was expected.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:131:20 Unresolved reference 'moveMoney'.
e: app/src/main/java/com/budgetflow/app/ui/screens/GoalsScreen.kt:155:48 Unresolved reference 'formatLong'.
```

## Tests
```
```

## Ce qui a échoué
```
* What went wrong:
Execution failed for task ':app:compileDebugKotlin'.
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
   > Compilation error. See log for more details

* Try:
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.

* Exception is:
org.gradle.api.tasks.TaskExecutionException: Execution failed for task ':app:compileDebugKotlin'.
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.lambda$executeIfValid$1(ExecuteActionsTaskExecuter.java:130)
	at org.gradle.internal.Try$Failure.ifSuccessfulOrElse(Try.java:293)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.executeIfValid(ExecuteActionsTaskExecuter.java:128)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.execute(ExecuteActionsTaskExecuter.java:116)
	at org.gradle.api.internal.tasks.execution.ProblemsTaskPathTrackingTaskExecuter.execute(ProblemsTaskPathTrackingTaskExecuter.java:40)
	at org.gradle.api.internal.tasks.execution.FinalizePropertiesTaskExecuter.execute(FinalizePropertiesTaskExecuter.java:46)
	at org.gradle.api.internal.tasks.execution.ResolveTaskExecutionModeExecuter.execute(ResolveTaskExecutionModeExecuter.java:51)
	at org.gradle.api.internal.tasks.execution.SkipTaskWithNoActionsExecuter.execute(SkipTaskWithNoActionsExecuter.java:57)
	at org.gradle.api.internal.tasks.execution.SkipOnlyIfTaskExecuter.execute(SkipOnlyIfTaskExecuter.java:74)
	at org.gradle.api.internal.tasks.execution.CatchExceptionTaskExecuter.execute(CatchExceptionTaskExecuter.java:36)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.executeTask(EventFiringTaskExecuter.java:77)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:55)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
```

## Début du journal
```
== SDK Android (sdkmanager : /usr/local/lib/android/sdk/cmdline-tools/latest/bin/sdkmanager, ANDROID_HOME=/usr/local/lib/android/sdk)
yes: standard output: Broken pipe
Loading package information...                                                  Loading local repository...                                                     [                                       ] 3% Loading local repository...        [                                       ] 3% Fetch remote repository...         [=                                      ] 3% Fetch remote repository...         [=                                      ] 4% Fetch remote repository...         [=                                      ] 5% Fetch remote repository...         [==                                     ] 5% Fetch remote repository...         [==                                     ] 6% Fetch remote repository...         [==                                     ] 7% Fetch remote repository...         [==                                     ] 7% Computing updates...               [===                                    ] 8% Computing updates...               [===                                    ] 10% Computing updates...              [=======================================] 100% Computing updates...             

== Gradle
Starting a Gradle Daemon (subsequent builds will be faster)
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:mergeDebugNativeDebugMetadata NO-SOURCE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:generateDebugBuildConfig
> Task :app:generateDebugResValues
> Task :app:checkDebugAarMetadata
> Task :app:mapDebugSourceSetPaths
> Task :app:generateDebugResources
> Task :app:packageDebugResources
> Task :app:createDebugCompatibleScreenManifests
> Task :app:extractDeepLinksDebug
> Task :app:parseDebugLocalResources
> Task :app:mergeDebugResources
> Task :app:processDebugMainManifest
> Task :app:processDebugManifest
> Task :app:processDebugManifestForPackage
> Task :app:javaPreCompileDebug
> Task :app:mergeDebugShaders
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:mergeDebugAssets
> Task :app:compressDebugAssets
> Task :app:desugarDebugFileDependencies
> Task :app:mergeDebugJniLibFolders
> Task :app:checkDebugDuplicateClasses
> Task :app:mergeDebugNativeLibs
> Task :app:processDebugResources
> Task :app:validateSigningDebug
> Task :app:mergeLibDexDebug
> Task :app:writeDebugAppMetadata
> Task :app:writeDebugSigningConfigVersions
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest
```

## Fin du journal
```
	at org.gradle.internal.execution.steps.HandleStaleOutputsStep.execute(HandleStaleOutputsStep.java:41)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.lambda$execute$0(AssignMutableWorkspaceStep.java:35)
	at org.gradle.api.internal.tasks.execution.TaskExecution$4.withWorkspace(TaskExecution.java:289)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.execute(AssignMutableWorkspaceStep.java:31)
	at org.gradle.internal.execution.steps.AssignMutableWorkspaceStep.execute(AssignMutableWorkspaceStep.java:22)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:40)
	at org.gradle.internal.execution.steps.ChoosePipelineStep.execute(ChoosePipelineStep.java:23)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.lambda$execute$2(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:67)
	at org.gradle.internal.execution.steps.ExecuteWorkBuildOperationFiringStep.execute(ExecuteWorkBuildOperationFiringStep.java:39)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:46)
	at org.gradle.internal.execution.steps.IdentityCacheStep.execute(IdentityCacheStep.java:34)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:48)
	at org.gradle.internal.execution.steps.IdentifyStep.execute(IdentifyStep.java:35)
	at org.gradle.internal.execution.impl.DefaultExecutionEngine$1.execute(DefaultExecutionEngine.java:61)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.executeIfValid(ExecuteActionsTaskExecuter.java:127)
	at org.gradle.api.internal.tasks.execution.ExecuteActionsTaskExecuter.execute(ExecuteActionsTaskExecuter.java:116)
	at org.gradle.api.internal.tasks.execution.ProblemsTaskPathTrackingTaskExecuter.execute(ProblemsTaskPathTrackingTaskExecuter.java:40)
	at org.gradle.api.internal.tasks.execution.FinalizePropertiesTaskExecuter.execute(FinalizePropertiesTaskExecuter.java:46)
	at org.gradle.api.internal.tasks.execution.ResolveTaskExecutionModeExecuter.execute(ResolveTaskExecutionModeExecuter.java:51)
	at org.gradle.api.internal.tasks.execution.SkipTaskWithNoActionsExecuter.execute(SkipTaskWithNoActionsExecuter.java:57)
	at org.gradle.api.internal.tasks.execution.SkipOnlyIfTaskExecuter.execute(SkipOnlyIfTaskExecuter.java:74)
	at org.gradle.api.internal.tasks.execution.CatchExceptionTaskExecuter.execute(CatchExceptionTaskExecuter.java:36)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.executeTask(EventFiringTaskExecuter.java:77)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:55)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter$1.call(EventFiringTaskExecuter.java:52)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.api.internal.tasks.execution.EventFiringTaskExecuter.execute(EventFiringTaskExecuter.java:52)
	at org.gradle.execution.plan.LocalTaskNodeExecutor.execute(LocalTaskNodeExecutor.java:42)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:331)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$InvokeNodeExecutorsAction.execute(DefaultTaskExecutionGraph.java:318)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.lambda$execute$0(DefaultTaskExecutionGraph.java:314)
	at org.gradle.internal.operations.CurrentBuildOperationRef.with(CurrentBuildOperationRef.java:85)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:314)
	at org.gradle.execution.taskgraph.DefaultTaskExecutionGraph$BuildOperationAwareExecutionAction.execute(DefaultTaskExecutionGraph.java:303)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.execute(DefaultPlanExecutor.java:459)
	at org.gradle.execution.plan.DefaultPlanExecutor$ExecutorWorker.run(DefaultPlanExecutor.java:376)
	at org.gradle.internal.concurrent.ExecutorPolicy$CatchAndRecordFailures.onExecute(ExecutorPolicy.java:64)
	at org.gradle.internal.concurrent.AbstractManagedExecutor$1.run(AbstractManagedExecutor.java:48)
Caused by: org.jetbrains.kotlin.gradle.tasks.CompilationErrorException: Compilation error. See log for more details
	at org.jetbrains.kotlin.gradle.tasks.TasksUtilsKt.throwExceptionIfCompilationFailed(tasksUtils.kt:21)
	at org.jetbrains.kotlin.compilerRunner.GradleKotlinCompilerWork.run(GradleKotlinCompilerWork.kt:119)
	at org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction.execute(GradleCompilerRunnerWithWorkers.kt:74)
	at org.gradle.workers.internal.DefaultWorkerServer.execute(DefaultWorkerServer.java:63)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.create(NoIsolationWorkerFactory.java:66)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1$1.create(NoIsolationWorkerFactory.java:62)
	at org.gradle.internal.classloader.ClassLoaderUtils.executeInClassloader(ClassLoaderUtils.java:100)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1.lambda$execute$0(NoIsolationWorkerFactory.java:62)
	at org.gradle.workers.internal.AbstractWorker$1.call(AbstractWorker.java:44)
	at org.gradle.workers.internal.AbstractWorker$1.call(AbstractWorker.java:41)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:210)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$CallableBuildOperationWorker.execute(DefaultBuildOperationRunner.java:205)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:67)
	at org.gradle.internal.operations.DefaultBuildOperationRunner$2.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:167)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.execute(DefaultBuildOperationRunner.java:60)
	at org.gradle.internal.operations.DefaultBuildOperationRunner.call(DefaultBuildOperationRunner.java:54)
	at org.gradle.workers.internal.AbstractWorker.executeWrappedInBuildOperation(AbstractWorker.java:41)
	at org.gradle.workers.internal.NoIsolationWorkerFactory$1.execute(NoIsolationWorkerFactory.java:59)
	at org.gradle.workers.internal.DefaultWorkerExecutor.lambda$submitWork$0(DefaultWorkerExecutor.java:174)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.runExecution(DefaultConditionalExecutionQueue.java:194)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.access$700(DefaultConditionalExecutionQueue.java:127)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner$1.run(DefaultConditionalExecutionQueue.java:169)
	at org.gradle.internal.Factories$1.create(Factories.java:31)
	at org.gradle.internal.work.DefaultWorkerLeaseService.withLocks(DefaultWorkerLeaseService.java:263)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:127)
	at org.gradle.internal.work.DefaultWorkerLeaseService.runAsWorkerThread(DefaultWorkerLeaseService.java:132)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.runBatch(DefaultConditionalExecutionQueue.java:164)
	at org.gradle.internal.work.DefaultConditionalExecutionQueue$ExecutionRunner.run(DefaultConditionalExecutionQueue.java:133)
	... 2 more


BUILD FAILED in 33s
31 actionable tasks: 31 executed
```
