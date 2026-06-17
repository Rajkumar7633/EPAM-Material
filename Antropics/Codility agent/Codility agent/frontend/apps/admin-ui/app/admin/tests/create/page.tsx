"use client";

import { useState } from "react";
import { apiUrl } from "../../../lib/api";
import { useForm } from "react-hook-form";

type FormValues = {
  title: string;
};

type AiFormValues = {
  topic: string;
  difficulty: string;
  count: number;
};
type QuestionFormValues = {
  title: string;
  statement: string;
  languagesCsv: string;
  sampleInput: string;
  sampleOutput: string;
  hiddenInput: string;
  hiddenOutput: string;
};

export default function CreateTestPage() {
  const [result, setResult] = useState<string>("");
  const [aiResult, setAiResult] = useState<string>("");
  const [questionResult, setQuestionResult] = useState<string>("");
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormValues>();
  const {
    register: registerAi,
    handleSubmit: handleSubmitAi,
    formState: { errors: aiErrors, isSubmitting: isAiSubmitting }
  } = useForm<AiFormValues>({
    defaultValues: { topic: "arrays", difficulty: "medium", count: 3 }
  });
  const {
    register: registerQuestion,
    handleSubmit: handleSubmitQuestion,
    formState: { errors: questionErrors, isSubmitting: isQuestionSubmitting }
  } = useForm<QuestionFormValues>({
    defaultValues: {
      title: "Two Sum",
      statement: "Given an array and target, return indices of two numbers that add to target.",
      languagesCsv: "java,cpp,python",
      sampleInput: "4\n2 7 11 15\n9",
      sampleOutput: "0 1",
      hiddenInput: "5\n1 2 3 4 5\n6",
      hiddenOutput: "0 4"
    }
  });

  const onSubmit = async (values: FormValues) => {
    const res = await fetch(apiUrl("/api/test-management/tests"), {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(values)
    });
    const data = await res.json();
    setResult(`Created test ID: ${data.id ?? "unknown"} | status: ${data.status ?? "DRAFT"}`);
  };

  const onGenerateAiQuestions = async (values: AiFormValues) => {
    const res = await fetch(apiUrl("/api/test-management/questions/generate"), {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(values)
    });
    const data = await res.json();
    setAiResult(
      `AI generation completed | provider=${data.provider ?? "unknown"} | topic=${data.topic ?? values.topic} | count=${data.count ?? values.count}`
    );
  };

  const onCreateCodingQuestion = async (values: QuestionFormValues) => {
    const payload = {
      title: values.title,
      statement: values.statement,
      languages: values.languagesCsv.split(",").map((v) => v.trim()).filter(Boolean),
      testCases: [
        { inputData: values.sampleInput, expectedOutput: values.sampleOutput, hiddenCase: false },
        { inputData: values.hiddenInput, expectedOutput: values.hiddenOutput, hiddenCase: true }
      ]
    };
    const res = await fetch(apiUrl("/api/test-management/questions"), {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const data = await res.json();
    setQuestionResult(`Question created: ID=${data.id ?? "N/A"} | title=${data.title ?? values.title}`);
  };

  return (
    <main style={{ padding: 24 }}>
      <h1>Create Test</h1>
      <form onSubmit={handleSubmit(onSubmit)} style={{ display: "grid", gap: 12, maxWidth: 480 }}>
        <label htmlFor="title">Title</label>
        <input id="title" {...register("title", { required: true })} />
        {errors.title && <p>Title is required</p>}
        <button type="submit" disabled={isSubmitting}>Create</button>
      </form>
      {result ? <p>{result}</p> : null}

      <hr style={{ margin: "20px 0" }} />
      <h2>AI Question Generation</h2>
      <form onSubmit={handleSubmitAi(onGenerateAiQuestions)} style={{ display: "grid", gap: 12, maxWidth: 480 }}>
        <label htmlFor="topic">Topic</label>
        <input id="topic" {...registerAi("topic", { required: true })} />
        {aiErrors.topic && <p>Topic is required</p>}

        <label htmlFor="difficulty">Difficulty</label>
        <select id="difficulty" {...registerAi("difficulty", { required: true })}>
          <option value="easy">easy</option>
          <option value="medium">medium</option>
          <option value="hard">hard</option>
        </select>
        {aiErrors.difficulty && <p>Difficulty is required</p>}

        <label htmlFor="count">Number of questions</label>
        <input
          id="count"
          type="number"
          {...registerAi("count", { required: true, min: 1, max: 20, valueAsNumber: true })}
        />
        {aiErrors.count && <p>Count should be between 1 and 20</p>}

        <button type="submit" disabled={isAiSubmitting}>Generate via Agent</button>
      </form>
      {aiResult ? <p>{aiResult}</p> : null}

      <hr style={{ margin: "20px 0" }} />
      <h2>Create Coding Question (Sample + Hidden Tests)</h2>
      <form onSubmit={handleSubmitQuestion(onCreateCodingQuestion)} style={{ display: "grid", gap: 12, maxWidth: 700 }}>
        <label htmlFor="q-title">Question title</label>
        <input id="q-title" {...registerQuestion("title", { required: true })} />
        {questionErrors.title && <p>Title is required</p>}

        <label htmlFor="q-statement">Problem statement</label>
        <textarea id="q-statement" rows={4} {...registerQuestion("statement", { required: true })} />
        {questionErrors.statement && <p>Statement is required</p>}

        <label htmlFor="q-langs">Allowed languages (comma separated)</label>
        <input id="q-langs" {...registerQuestion("languagesCsv", { required: true })} />

        <label htmlFor="sample-in">Sample test input (visible)</label>
        <textarea id="sample-in" rows={3} {...registerQuestion("sampleInput", { required: true })} />
        <label htmlFor="sample-out">Sample test output (visible)</label>
        <textarea id="sample-out" rows={2} {...registerQuestion("sampleOutput", { required: true })} />

        <label htmlFor="hidden-in">Hidden test input</label>
        <textarea id="hidden-in" rows={3} {...registerQuestion("hiddenInput", { required: true })} />
        <label htmlFor="hidden-out">Hidden test output</label>
        <textarea id="hidden-out" rows={2} {...registerQuestion("hiddenOutput", { required: true })} />

        <button type="submit" disabled={isQuestionSubmitting}>Create Question with Hidden Tests</button>
      </form>
      {questionResult ? <p>{questionResult}</p> : null}
    </main>
  );
}
