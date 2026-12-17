package com.example.data.caps

enum class Grade(val displayName: String, val level: Int) {
    GRADE_10("Grade 10", 10),
    GRADE_11("Grade 11", 11),
    GRADE_12("Grade 12", 12)
}

enum class Difficulty(val displayName: String, val targetCognitiveLevel: String) {
    EASY("Easy", "Knowledge & Routine Procedures (CAPS Level 1-2)"),
    MEDIUM("Medium", "Complex Procedures (CAPS Level 3)"),
    DIFFICULT("Difficult", "Problem Solving & Non-Routine (CAPS Level 4)")
}

enum class ExamPaper(val label: String) {
    PAPER_1("Paper 1 (Algebra, Calculus, Finance, Number Patterns)"),
    PAPER_2("Paper 2 (Geometry, Trigonometry, Analytical Geometry, Statistics)")
}

data class CapsSubtopic(
    val id: String,
    val name: String,
    val description: String,
    val commonMarksRange: IntRange = 3..8
)

data class CapsTopic(
    val id: String,
    val name: String,
    val grade: Grade,
    val paper: ExamPaper,
    val subtopics: List<CapsSubtopic>
)

object CapsCurriculumRepository {

    val topics: List<CapsTopic> = listOf(
        // GRADE 10
        CapsTopic(
            id = "g10_algebra",
            name = "Algebraic Expressions & Fractions",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g10_alg_1", "Trinomial Factorisation", "Factorising expressions of form ax² + bx + c", 2..5),
                CapsSubtopic("g10_alg_2", "Difference of Two Squares & Grouping", "Grouping in pairs and difference of squares", 2..4),
                CapsSubtopic("g10_alg_3", "Sum and Difference of Cubes", "Factorising a³ ± b³ into linear and quadratic factors", 3..5),
                CapsSubtopic("g10_alg_4", "Algebraic Fractions", "Simplification, multiplication, division and addition of fractions", 4..7)
            )
        ),
        CapsTopic(
            id = "g10_exponents",
            name = "Exponents & Surds",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g10_exp_1", "Laws of Rational Exponents", "Applying exponent laws with rational indices", 2..5),
                CapsSubtopic("g10_exp_2", "Exponential Equations", "Solving equations where the variable is in the exponent", 3..6),
                CapsSubtopic("g10_exp_3", "Surds & Estimation", "Simplifying surds between consecutive integers", 2..4)
            )
        ),
        CapsTopic(
            id = "g10_equations",
            name = "Equations & Inequalities",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g10_eq_1", "Linear Equations & Inequalities", "Solving linear equations and representing solutions on number lines", 2..4),
                CapsSubtopic("g10_eq_2", "Quadratic Equations by Factorisation", "Solving quadratic equations of form ax² + bx + c = 0", 3..5),
                CapsSubtopic("g10_eq_3", "Simultaneous Linear Equations", "Solving systems of two linear equations in two variables", 4..6),
                CapsSubtopic("g10_eq_4", "Literal Equations", "Changing the subject of a formula", 2..4)
            )
        ),
        CapsTopic(
            id = "g10_patterns",
            name = "Number Patterns",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g10_pat_1", "Linear Number Patterns", "Investigating patterns with a constant first difference Tn = an + b", 2..6)
            )
        ),
        CapsTopic(
            id = "g10_functions",
            name = "Functions & Graphs",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g10_fn_1", "Straight Line Graphs", "f(x) = ax + q, gradient and intercepts", 3..6),
                CapsSubtopic("g10_fn_2", "Parabola", "f(x) = ax² + q, axis of symmetry, turning point, domain and range", 4..8),
                CapsSubtopic("g10_fn_3", "Hyperbola", "f(x) = a/x + q, asymptotes, domain and range", 4..8),
                CapsSubtopic("g10_fn_4", "Exponential Graph", "f(x) = a·b^x + q (b > 0, b ≠ 1), horizontal asymptote", 4..8)
            )
        ),
        CapsTopic(
            id = "g10_finance",
            name = "Finance, Growth & Decay",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g10_fin_1", "Simple & Compound Interest", "A = P(1 + in) and A = P(1 + i)ⁿ", 3..6),
                CapsSubtopic("g10_fin_2", "Hire Purchase & Inflation", "Calculating deposits, total repayments and inflation impact", 4..7)
            )
        ),
        CapsTopic(
            id = "g10_trig",
            name = "Trigonometry",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g10_trig_1", "Definitions & Right-Angled Triangles", "sin θ, cos θ, tan θ in right triangles", 3..6),
                CapsSubtopic("g10_trig_2", "Special Angles", "Values for 0°, 30°, 45°, 60°, 90° without calculators", 3..5),
                CapsSubtopic("g10_trig_3", "Basic Trig Graphs", "y = a sin x + q, y = a cos x + q, y = a tan x + q", 4..8)
            )
        ),
        CapsTopic(
            id = "g10_analytical",
            name = "Analytical Geometry",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g10_ana_1", "Distance & Midpoint", "Distance formula d = √((x₂-x₁)²+(y₂-y₁)²) and midpoint coordinates", 3..6),
                CapsSubtopic("g10_ana_2", "Gradient & Collinear Points", "m = (y₂-y₁)/(x₂-x₁), parallel lines m₁=m₂, perpendicular lines m₁·m₂=-1", 3..7)
            )
        ),
        CapsTopic(
            id = "g10_euclidean",
            name = "Euclidean Geometry",
            grade = Grade.GRADE_10,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g10_euc_1", "Properties of Quadrilaterals", "Parallelogram, rhombus, rectangle, square, trapezium, kite", 4..8),
                CapsSubtopic("g10_euc_2", "Midpoint Theorem", "Line segment joining midpoints of two sides of a triangle", 4..7)
            )
        ),

        // GRADE 11
        CapsTopic(
            id = "g11_equations",
            name = "Equations & Inequalities",
            grade = Grade.GRADE_11,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g11_eq_1", "Quadratic Equations & Formula", "Solving ax² + bx + c = 0 via quadratic formula and completing square", 3..6),
                CapsSubtopic("g11_eq_2", "Quadratic Inequalities", "Solving ax² + bx + c ≥ 0 using critical values and number lines", 3..5),
                CapsSubtopic("g11_eq_3", "Surd Equations", "Solving equations with radical expressions and checking for extraneous roots", 4..6),
                CapsSubtopic("g11_eq_4", "Substitution / K-Method", "Solving complex equations using temporary variable substitution", 4..6),
                CapsSubtopic("g11_eq_5", "Nature of Roots", "Discriminant Δ = b² - 4ac (real, equal, non-real, rational)", 3..6)
            )
        ),
        CapsTopic(
            id = "g11_patterns",
            name = "Quadratic Number Patterns",
            grade = Grade.GRADE_11,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g11_pat_1", "General Term Tn = an² + bn + c", "Finding constant second difference 2a, 3a+b, a+b+c", 4..8),
                CapsSubtopic("g11_pat_2", "Pattern Analysis", "Determining which term equals a given value, finding maximum/minimum", 4..6)
            )
        ),
        CapsTopic(
            id = "g11_functions",
            name = "Functions & Graphs",
            grade = Grade.GRADE_11,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g11_fn_1", "Parabola with Shifts", "f(x) = a(x - p)² + q, turning point (p, q), axis of symmetry x = p", 4..9),
                CapsSubtopic("g11_fn_2", "Hyperbola with Shifts", "f(x) = a/(x - p) + q, asymptotes x = p, y = q", 4..8),
                CapsSubtopic("g11_fn_3", "Exponential Graphs with Shifts", "f(x) = a·b^(x - p) + q, asymptote y = q", 4..8)
            )
        ),
        CapsTopic(
            id = "g11_trig",
            name = "Trigonometry",
            grade = Grade.GRADE_11,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g11_trig_1", "Reduction Formulae & Co-functions", "Angles 180° ± θ, 360° - θ, 90° ± θ, negative angles", 4..7),
                CapsSubtopic("g11_trig_2", "Trig Identities", "sin²θ + cos²θ = 1 and tan θ = sin θ / cos θ", 3..6),
                CapsSubtopic("g11_trig_3", "General Solutions", "Determining general solution of trigonometric equations", 5..8),
                CapsSubtopic("g11_trig_4", "Sine, Cosine & Area Rules", "Solving 2D non-right-angled triangles without right angles", 4..8)
            )
        ),
        CapsTopic(
            id = "g11_euclidean",
            name = "Euclidean Geometry (Circle Theorems)",
            grade = Grade.GRADE_11,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g11_euc_1", "Chords & Centre Theorems", "Line from centre perpendicular to chord; angle at centre = 2x angle at circumference", 4..7),
                CapsSubtopic("g11_euc_2", "Angles in Same Segment", "Angles subtended by chord in same segment are equal", 3..6),
                CapsSubtopic("g11_euc_3", "Cyclic Quadrilaterals", "Opposite angles sum to 180°; exterior angle equals interior opposite", 4..8),
                CapsSubtopic("g11_euc_4", "Tangents to Circles", "Tangent perpendicular to radius; Tan-chord theorem", 4..8)
            )
        ),
        CapsTopic(
            id = "g11_analytical",
            name = "Analytical Geometry",
            grade = Grade.GRADE_11,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g11_ana_1", "Angle of Inclination", "tan θ = m for straight line inclination", 3..5),
                CapsSubtopic("g11_ana_2", "Equation of a Straight Line", "y - y₁ = m(x - x₁), collinearity, geometric proofs", 4..8)
            )
        ),

        // GRADE 12
        CapsTopic(
            id = "g12_sequences",
            name = "Sequences & Series",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g12_seq_1", "Arithmetic Sequences & Series", "Tn = a + (n-1)d, Sn = n/2[2a + (n-1)d], proofs", 4..8),
                CapsSubtopic("g12_seq_2", "Geometric Sequences & Series", "Tn = ar^(n-1), Sn = a(r^n - 1)/(r - 1), proofs", 4..8),
                CapsSubtopic("g12_seq_3", "Sum to Infinity", "S∞ = a / (1 - r) for convergent series -1 < r < 1", 3..6),
                CapsSubtopic("g12_seq_4", "Sigma Notation & Mixed Patterns", "Evaluating expressions in sigma notation", 4..7)
            )
        ),
        CapsTopic(
            id = "g12_functions",
            name = "Functions & Inverses",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g12_inv_1", "Inverse of Linear Functions", "Determining f⁻¹(x) and reflection across y = x", 3..5),
                CapsSubtopic("g12_inv_2", "Inverse of Parabola (Quadratic)", "Restricting domain so inverse is a function", 4..7),
                CapsSubtopic("g12_inv_3", "Exponential & Logarithmic Functions", "Inverse of y = b^x as y = log_b(x)", 4..8)
            )
        ),
        CapsTopic(
            id = "g12_calculus",
            name = "Differential Calculus",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g12_calc_1", "First Principles Differentiation", "f'(x) = lim(h→0) [f(x+h) - f(x)] / h", 5..6),
                CapsSubtopic("g12_calc_2", "Rules of Differentiation", "D_x[x^n], product/power adjustments, finding derivatives", 3..6),
                CapsSubtopic("g12_calc_3", "Tangents to Curves", "Finding equation of tangent at a specific point on curve", 4..7),
                CapsSubtopic("g12_calc_4", "Cubic Polynomials & Graph Sketching", "Factorising cubic, intercepts, stationary points, points of inflection", 8..15),
                CapsSubtopic("g12_calc_5", "Optimization & Rates of Change", "Minimizing / maximizing area, volume, profit, rate problems", 5..10)
            )
        ),
        CapsTopic(
            id = "g12_finance",
            name = "Financial Mathematics",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_1,
            subtopics = listOf(
                CapsSubtopic("g12_fin_1", "Future Value Annuity", "Fv = x[((1 + i)ⁿ - 1) / i], sinking funds, savings", 4..7),
                CapsSubtopic("g12_fin_2", "Present Value Annuity", "Pv = x[(1 - (1 + i)⁻ⁿ) / i], home loans, outstanding balance", 4..8),
                CapsSubtopic("g12_fin_3", "Deferred Payments & Varying Rates", "Delayed first installment, changing interest rate periods", 4..8)
            )
        ),
        CapsTopic(
            id = "g12_trig",
            name = "Trigonometry (Compound & 3D)",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g12_trig_1", "Compound Angle Identities", "cos(α ± β) and sin(α ± β) proofs and applications", 4..8),
                CapsSubtopic("g12_trig_2", "Double Angle Identities", "sin 2α = 2sin α cos α, cos 2α = cos²α - sin²α = 2cos²α - 1 = 1 - 2sin²α", 4..8),
                CapsSubtopic("g12_trig_3", "2D & 3D Trigonometry", "Calculating heights, distances, angles in 3D using Sine/Cosine rules", 6..10)
            )
        ),
        CapsTopic(
            id = "g12_euclidean",
            name = "Euclidean Geometry (Proportionality & Similarity)",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g12_euc_1", "Proportionality Theorem", "Line parallel to one side of triangle divides other two sides proportionally", 5..8),
                CapsSubtopic("g12_euc_2", "Similarity of Triangles", "Equiangular triangles are similar; ratio of corresponding sides equal", 5..9),
                CapsSubtopic("g12_euc_3", "Combined Circle & Similarity Proofs", "Multi-step proofs synthesizing Grade 11 circle theorems and similarity", 6..12)
            )
        ),
        CapsTopic(
            id = "g12_analytical",
            name = "Analytical Geometry (Circles)",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_2,
            subtopics = listOf(
                CapsSubtopic("g12_ana_1", "Equation of a Circle", "(x - a)² + (y - b)² = r² with center (a, b) and radius r", 4..8),
                CapsSubtopic("g12_ana_2", "Tangent to a Circle", "Finding equation of tangent line perpendicular to radius at point of contact", 4..7),
                CapsSubtopic("g12_ana_3", "Intersecting & Touching Circles", "Conditions for circles touching internally or externally", 4..7)
            )
        ),
        CapsTopic(
            id = "g12_stats_prob",
            name = "Statistics & Counting Principles",
            grade = Grade.GRADE_12,
            paper = ExamPaper.PAPER_1, // Stats is Paper 2, Probability is Paper 1
            subtopics = listOf(
                CapsSubtopic("g12_stat_1", "Bivariate Data & Regression", "Scatter plots, line of best fit y = a + bx, correlation coefficient r", 4..8),
                CapsSubtopic("g12_prob_1", "Fundamental Counting Principle", "Permutations with/without repetition, arrangement of digits/letters", 4..8),
                CapsSubtopic("g12_prob_2", "Probability using Counting Principles", "Calculating probabilities of events with restrictions", 4..6)
            )
        )
    )

    fun getTopicsForGrade(grade: Grade): List<CapsTopic> {
        return topics.filter { it.grade == grade }
    }

    fun findTopic(topicId: String): CapsTopic? {
        return topics.find { it.id == topicId }
    }

    fun findSubtopic(topicId: String, subtopicId: String): CapsSubtopic? {
        return findTopic(topicId)?.subtopics?.find { it.id == subtopicId }
    }
}
