package il.ac.tau.cs.software1.bigram;

import java.io.IOException;
import java.lang.classfile.BufWriter;
import java.util.Locale;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;



public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File fromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String line = bufferedReader.readLine();
        String [] arr = new String[MAX_VOCABULARY_SIZE];
        int count = 0;
        int count2=0;
        while(line != null) {  
            String [] tokens = line.split("\\s+");
            for(int i = 0 ; i < tokens.length; i++){
                String n_word = normalizeWord(tokens[i]);
                if(n_word != null && findIndex(arr,n_word)==-1){
                    arr[count2+count]= n_word;
                    count2++;
            }
            if(count2+count>=MAX_VOCABULARY_SIZE)
                break;
            

            }
            count += count2;
            count2=0;
            line = bufferedReader.readLine();
            if(count2+count>=MAX_VOCABULARY_SIZE)
                break;
        }


        String [] result = new String[count];

        for(int i = 0 ; i<count; i++){
            result[i]=arr[i];
        }


        bufferedReader.close();
        return result;

    }









    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        File fromFile = new File(fileName);
        BufferedReader bufferedReader = new BufferedReader(new FileReader(fromFile));
        String line = bufferedReader.readLine();
        int [][] arr = new int[vocabulary.length][vocabulary.length];

        while(line !=null){

            String [] tokens = line.split("\\s+");
            
            for(int i = 0; i< tokens.length-1;i++){
                String n_word1 = normalizeWord(tokens[i]);
                String n_word2 = normalizeWord(tokens[i+1]);
                int index1 = findIndex(vocabulary , n_word1);
                int index2 = findIndex(vocabulary , n_word2);

                if(n_word1 != null && n_word2 !=null && index1 != -1 && index2 !=-1){
                    arr[index1][index2] += 1;
                }

            }
            
            line = bufferedReader.readLine();

        }
        bufferedReader.close();
        return arr;
    }









    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        File fileVoc = new File(fileName + VOC_FILE_SUFFIX );
        File fileCount = new File(fileName + COUNTS_FILE_SUFFIX );
        
        BufferedWriter bufferedWriterVoc = new BufferedWriter(new  FileWriter(fileVoc));
        BufferedWriter bufferedWriterCount = new BufferedWriter(new FileWriter(fileCount));

        int len = mVocabulary.length;
        bufferedWriterVoc.write(len+" words");
        bufferedWriterVoc.newLine();
        

        for(int i = 0; i<len;i++){
            bufferedWriterVoc.write(i+","+mVocabulary[i]);
            bufferedWriterVoc.newLine();
        }

        for(int i = 0 ; i < len ; i++){
            for(int j = 0; j< len; j++){
                if(mBigramCounts[i][j]>0){
                    bufferedWriterCount.write(i+","+j+":"+mBigramCounts[i][j]);
                    bufferedWriterCount.newLine();

            }}
        }

        
        bufferedWriterCount.close();
        bufferedWriterVoc.close();


    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        

        File fileVoc = new File(fileName + VOC_FILE_SUFFIX);
        File fileCount = new File(fileName + COUNTS_FILE_SUFFIX);
        
        BufferedReader bufferedReaderVoc = new BufferedReader(new FileReader(fileVoc));
        BufferedReader bufferedReaderCount = new BufferedReader(new FileReader(fileCount));


        String line = bufferedReaderVoc.readLine();
        String [] tokens = line.split("\\s+");
        int len = Integer.parseInt(tokens[0]);

        String [] arrVoc = new String[len];
        int [][] arrCount = new int[len][len];

        for(int i = 0; i < len ; i++){
            line = bufferedReaderVoc.readLine();
            int indexP = line.indexOf(",");
            arrVoc[i] = line.substring(indexP+1);
        }


        bufferedReaderVoc.close();

        line = bufferedReaderCount.readLine();

        while(line!=null && line != ""){
            int indexPsik= line.indexOf(",");
            int indexDots = line.indexOf(":"); 
            int row = Integer.parseInt(line.substring(0,indexPsik));
            int column = Integer.parseInt(line.substring(indexPsik+1, indexDots));
            arrCount[row][column] = Integer.parseInt(line.substring(indexDots+1));
            line = bufferedReaderCount.readLine();
        }
        bufferedReaderCount.close();
        mVocabulary = arrVoc;
        mBigramCounts = arrCount;
    }






    

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        // TODO: implement
        String [] tokens = sentence.split("\\s+");
        
        if(tokens.length == 1 && tokens[0].isEmpty())
            return true;
        if(tokens.length == 1){
            if(findIndex(mVocabulary, tokens[0])>=0)
                return true;
            else
                return false;
        }
        for(int i = 0; i<tokens.length-1; i++){
            int index1 = findIndex(mVocabulary, tokens[i]);
            int index2 = findIndex(mVocabulary, tokens[i+1]);

            if(index1 == -1 || index2 == -1 || mBigramCounts[index1][index2]==0)
                return false;
        }
            
        return true;

    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
