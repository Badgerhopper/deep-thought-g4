rep('''tests/com/deepthought/g4/PresenceRegression.java
''','''tests/com/deepthought/g4/PresenceRegression.java tests/com/deepthought/g4/PersonalityCoreRegression.java
''',key='wf')
rep('''          java -cp /tmp/life-tests com.deepthought.g4.CompanionFoundationRegression
          python3 tools/test_artificial_life.py''','''          java -cp /tmp/life-tests com.deepthought.g4.CompanionFoundationRegression
          java -cp /tmp/life-tests com.deepthought.g4.PersonalityCoreRegression
          python3 tools/test_artificial_life.py''',key='wf')
