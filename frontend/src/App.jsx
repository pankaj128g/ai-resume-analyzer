import {useEffect, useState} from 'react';

const API = 'http://localhost:8080/api/resumes';
export default function App() {
    const [file, setFile] = useState(null), [role, setRole] = useState('Java Backend Developer'), [loading, setLoading] = useState(false), [error, setError] = useState(''), [result, setResult] = useState(null), [history, setHistory] = useState([]);

    async function loadHistory() {
        try {
            const r = await fetch(API);
            if (r.ok) setHistory(await r.json())
        } catch {
        }
    }

    useEffect(() => {
        loadHistory()
    }, []);

    async function analyze(e) {
        e.preventDefault();
        setError('');
        setResult(null);
        if (!file) {
            setError('Please choose a PDF resume.');
            return
        }
        const data = new FormData();
        data.append('file', file);
        data.append('targetRole', role);
        setLoading(true);
        try {
            const r = await fetch(API + '/analyze', {method: 'POST', body: data});
            const body = await r.json();
            if (!r.ok) throw new Error(body.error || 'Analysis failed');
            setResult({...body, analysis: JSON.parse(body.resultJson)});
            loadHistory()
        } catch (err) {
            setError(err.message)
        } finally {
            setLoading(false)
        }
    }

    async function remove(id) {
        if (!confirm('Delete this analysis?')) return;
        await fetch(`${API}/${id}`, {method: 'DELETE'});
        if (result?.id === id) setResult(null);
        loadHistory()
    }

    const a = result?.analysis;
    return <main>
        <header>
            <div className="brand">✦ CareerFly AI</div>
            <span>AI-powered career insights</span></header>
        <section className="hero"><p className="eyebrow">SMARTER CAREER DECISIONS</p><h1>Know your resume.<br/><em>Unlock
            your potential.</em></h1><p className="sub">Upload your resume and get an AI-powered review, skill gap
            analysis and job recommendations.</p></section>
        <section className="panel"><h2>Analyze your resume</h2>
            <form onSubmit={analyze}><label>Target job role</label><input value={role}
                                                                          onChange={e => setRole(e.target.value)}
                                                                          required/><label>Resume PDF</label><input
                type="file" accept="application/pdf,.pdf" onChange={e => setFile(e.target.files[0])}/>{file &&
                <p className="file">Selected: {file.name}</p>}
                <button disabled={loading}>{loading ? 'Analyzing with Gemini…' : 'Analyze resume →'}</button>
            </form>
            {error && <p className="error">{error}</p>}<p className="hint">PDF only · Maximum 5 MB · Text-based PDFs</p>
        </section>
        {a && <section className="results">
            <div className="result-head">
                <div><p className="eyebrow">YOUR ANALYSIS</p><h2>{a.candidateName || 'Resume report'}</h2>
                    <p>{a.targetRole}</p></div>
                <div className="score"><strong>{a.resumeScore}</strong><span>/100</span></div>
            </div>
            <div className="summary"><h3>AI Summary</h3><p>{a.summary}</p></div>
            <div
                className="grid">{[['Technical skills', a.technicalSkills], ['Soft skills', a.softSkills], ['Matched skills', a.matchedSkills], ['Skills to improve', a.missingSkills], ['Recommended roles', a.recommendedRoles], ['Strengths', a.strengths], ['Improvements', a.improvements], ['Suggested learning', a.suggestedLearning]].map(([title, items]) =>
                <article className="tile" key={title}><h3>{title}</h3>{(items || []).length ?
                    <ul>{items.map((x, i) => <li key={i}>{x}</li>)}</ul> : <p>None identified</p>}</article>)}</div>
        </section>}
        <section className="history"><h2>Previous analyses</h2>{history.length === 0 ?
            <p className="hint">Your saved analyses will appear here.</p> : history.map(h => <div
                className="history-row" key={h.id}>
                <div><b>{h.candidateName || h.fileName}</b><p>{h.targetRole} · Score: {h.score}/100</p></div>
                <button className="delete" onClick={() => remove(h.id)}>Delete</button>
            </div>)}</section>
        <footer>CareerFly AI · Built with Java Spring Boot & Google Gemini</footer>
    </main>
}
