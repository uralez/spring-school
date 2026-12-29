(function () {
    var dialog = document.getElementById('prompt-dialog');
    if (!dialog) {
        return;
    }
    var subject = document.getElementById('p-subject');
    var cls = document.getElementById('p-class');
    var topic = document.getElementById('p-topic');
    var count = document.getElementById('p-count');
    var lang = document.getElementById('p-lang');
    var generate = document.getElementById('p-generate');
    var text = document.getElementById('p-text');
    var copy = document.getElementById('p-copy');

    function chapterName(t) {
        return (t || '').replace(/\s*\(\d+\s+of\s+\d+\)\s*$/, '');
    }

    function totalLessons(t) {
        var m = (t || '').match(/\((\d+)\s+of\s+(\d+)\)/);
        return m ? m[2] : '1';
    }

    function ready() {
        generate.disabled = !(subject.value.trim() && cls.value.trim() && topic.value.trim()
            && parseInt(count.value, 10) > 0);
    }

    function buildPrompt() {
        var main = lang.value === 'RU' ? 'Russian' : 'English';
        var other = lang.value === 'RU' ? 'English' : 'Russian';
        var prev = dialog.dataset.prev;
        var startRule = prev
            ? 'CLASSWORK START: 3 very easy tasks for the first 5 minutes, on the topic of the PREVIOUS lesson. '
            + 'For the first lesson of this series the previous topic is: "' + prev + '". '
            + 'For the other lessons it is the previous lesson of this series.'
            : 'CLASSWORK START: 3 very easy tasks for the first 5 minutes, on the topic of the previous lesson of this series. '
            + 'For the first lesson leave this part empty.';
        return [
            'You are helping a teacher prepare lessons. Subject: ' + subject.value.trim()
            + '. Class: ' + cls.value.trim() + '.',
            'Attached are screenshots of the textbook pages for the topic: ' + topic.value.trim() + '.',
            'Write ' + count.value + ' lessons of 45 minutes on this topic, in order.',
            '',
            'Rules:',
            '1. Use your own words and your own examples. Do not copy sentences, tasks or numbers from the textbook.',
            '2. The main language of the lesson is ' + main + '. Use simple language. Every lecture paragraph is '
            + 'followed by its translation into ' + other + ' as a separate paragraph that starts with "> ". '
            + 'The translation must be complete: never write "see the formula", write the formula again.',
            '3. Formulas in LaTeX: $x^2$ inside a line, $$x^2$$ on a separate line. Do not use \\( \\) or \\[ \\]. '
            + 'Write units like $\\text{m/s}$.',
            '4. Output each lesson as a separate code block, so it can be copied.',
            '5. Every lesson has exactly these parts, in this order, and every part starts with its marker line:',
            '',
            '=== TOPIC ===',
            '=== OBJECTIVES ===',
            '=== WHY LEARN THIS ===',
            '=== WARM UP ===',
            '=== HOOK ===',
            '=== INTERACTIVE EXPLANATION ===',
            '=== PRACTICE ===',
            '=== CONCLUSION ===',
            '=== MINUTES ===',
            '=== CLASSWORK START ===',
            '=== CLASSWORK START SOLUTION ===',
            '=== CLASSWORK START TRANSLATION ===',
            '=== LECTURE ===',
            '=== CLASSWORK JOINT ===',
            '=== CLASSWORK JOINT TRANSLATION ===',
            '=== CLASSWORK END ===',
            '=== CLASSWORK END SOLUTION ===',
            '=== CLASSWORK END TRANSLATION ===',
            '=== HOMEWORK ===',
            '=== HOMEWORK SOLUTION ===',
            '=== HOMEWORK TRANSLATION ===',
            '',
            '6. ' + startRule,
            '7. LECTURE: the explanation, with a translation after every paragraph.',
            '8. CLASSWORK JOINT: 2-3 tasks to solve together in class, with short worked solutions.',
            '9. CLASSWORK END: 3 short tasks for the last 5 minutes.',
            '10. HOMEWORK: only 2 tasks, about 15-20 minutes in total.',
            '11. SOLUTION parts: one short line per task with the answer and the key step. No long explanations.',
            '12. TRANSLATION parts: the complete translation into ' + other
            + ' of the part before them, as one block (not paragraph by paragraph). Keep the task numbers and the formulas.',
            '13. OBJECTIVES (in ' + main + '): 2-3 bullet points starting with "Students will be able to". '
            + 'WHY LEARN THIS (in ' + main + '): 1-2 sentences about where this is used in real life.',
            '14. The parts WARM UP, HOOK, INTERACTIVE EXPLANATION, PRACTICE, CONCLUSION are notes for the teacher. '
            + 'Write them in Russian, short and practical. '
            + 'WARM UP (2-5 min): a short game or physical activity, not just questions; give one main idea and one backup. '
            + 'Ideas: pass a ball and name a quantity, then its unit, then the next quantity; hangman with a term from the previous topics '
            + '(give the word and the number of letters); three true/false statements with a demonstration; guess a quantity; '
            + 'a riddle built from formula symbols. '
            + 'HOOK (about 5 min): a question or a short story that connects the topic to real life, with a number to calculate if possible. '
            + 'INTERACTIVE EXPLANATION (about 15 min): how to explain with the students taking part, based on the LECTURE. '
            + 'PRACTICE (about 15 min): which tasks of CLASSWORK JOINT and CLASSWORK END to use and how to organize the work. '
            + 'CONCLUSION (about 5 min): 2-3 closing questions.',
            '15. MINUTES: five whole numbers separated by commas for warm up, hook, explanation, practice and conclusion. '
            + 'The sum must be exactly 45. Move the minutes between the parts according to how much content the lesson has.',
            '16. If the textbook pages are loaded, add the following as the first homework item: '
            + 'read such-and-such paragraph and such-and-such pages of the textbook.',
            '17. Do not write anything outside the code blocks.'
        ].join('\n');
    }

    document.getElementById('open-prompt').addEventListener('click', function () {
        subject.value = dialog.dataset.subject || '';
        cls.value = dialog.dataset.class || '';
        lang.value = dialog.dataset.lang === 'RU' ? 'RU' : 'EN';
        topic.value = chapterName(dialog.dataset.topic);
        count.value = totalLessons(dialog.dataset.topic);
        text.hidden = true;
        copy.hidden = true;
        ready();
        dialog.showModal();
    });

    [subject, cls, topic, count].forEach(function (el) {
        el.addEventListener('input', ready);
    });

    generate.addEventListener('click', function () {
        text.value = buildPrompt();
        text.hidden = false;
        copy.hidden = false;
    });

    copy.addEventListener('click', function () {
        navigator.clipboard.writeText(text.value);
    });

    document.getElementById('p-close').addEventListener('click', function () {
        dialog.close();
    });
})();