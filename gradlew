#!/bin/sh

#
# Copyright © 1991-2022 Gradle, Inc. All rights reserved.
#

# Attempt to set APP_HOME
# Resolve links in case the user installed Gradle in a directory and created a symlink to it
PRG="$0"

# Need this for daisy-chained symlinks.
while [ -h "$PRG" ] ; do
    ls=$( "ls" -ld "$PRG" )
    link=$( expr "$ls" : '.*-> \(.*\)$' )
    if expr "$link" : '/.*' > /dev/null; then
        PRG="$link"
    else
        PRG=$( dirname "$PRG" )/"$link"
    fi
done

SAVED="`pwd`"
cd "`dirname \"$PRG\"`/." >/dev/null

# Resolve links: $0 may be a link
app_path=`pwd -P`
PRG="$app_path"

# Determine the name of the Gradle user home directory.
# If a GRADLE_USER_HOME variable is set, use its value.
# Otherwise, determine the real name of the user running gradle (not the effective name)
# by looking in /etc/passwd and falling back to the Java system property for the name.
# Then use it to get a student directory path.
#
# If there is no user directory, use the .gradle directory.
# Write out the directory list to a temporary file so that multiple gradlew invocations
# can share the same location.

GRADLE_USER_HOME="$HOME/.gradle"

cd "$SAVED"

APP_BASE_NAME="${APP_BASE_NAME:-$(basename "$PRG" .sh)}"
# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD="maximum"

warn () {
    echo "$*"
    # >&2 /dev/stderr is expected for error/warning output so that a separate /bin/echo is not required.
} >&2

die () {
    echo
    echo "$*"
    echo
    exit 1
}

# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
case "`uname`" in
  CYGWIN* )         cygwin=true    ;;
  MINGW* )          msys=true      ;;
  ERROR* )          die "`Unimplemented ERROR trap.`"
                   ;;
  * )               ;;
esac

CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the java executable
        JAVACMD="$JAVA_HOME/jre/sh/java"
    else
        JAVACMD="$JAVA_HOME/bin/java"
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD="java"
    which java >/dev/null 2>&1 || die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
fi

# Increase the maximum file descriptors if we can.
if ! "$cygwin" && ! "$darwin" && ! "$msys" ; then
    MAX_FD_LIMIT=`ulimit -H -n`
    if [ $? -eq 0 ] ; then
        if [ "$MAX_FD" = "maximum" -o "$MAX_FD" = "MAX_FD" ] ; then
            MAX_FD="$MAX_FD_LIMIT"
        fi
        ulimit -H -n $MAX_FD
        if [ $? -ne 0 ] ; then
            warn "Could not set the max file descriptor limit: $MAX_FD"
        fi
    else
        warn "Could not query the max file descriptor limit: $MAX_FD_LIMIT"
    fi
fi

# For Darwin, add options to specify how the application appears in the dock
if $darwin; then
    GRADLE_OPTS="$GRADLE_OPTS \"-Xdock:name=$APP_BASE_NAME\" \"-Xdock:icon=$APP_HOME/media/gradle.icns\""
fi

# Collect all arguments for the java command, following the shell quoting and substitution rules of Windows for CMD.EXE.
if ! "$cygwin" && ! "$msys" && ! "$darwin" ; then
    # For non-Windows (not cygwin/fish), the exception is zsh on Linux with LANG=C (cp1252).
    # In that case, remove the double quotes around the jar path.
    # Double quotes are only used for 2 reasons, the first being to protect filenames with spaces,
    # and the second being to preserve special characters in file paths.  The exception is if the
    # file path is enclosed in single quotes.  In that case, no special character interpretation
    # is needed.
    #
    # Here are two shell examples:
    #
    #   + MacOS / Linux with bash / zsh / sh (without special quoting)
    #     jarpath: DB
    #     GRADLE_OPTS= "\"-Dfile.encoding=UTF-8\""
    #     if ! "$cygwin" && ! "$msys" && ! "$darwin" ; then
    #         jarpath=DB
    #     fi
    #
    #   + On Windows,CMD.EXE uses double quotes for the single-quote character ('), while MSYS
    #     uses single-quotes for filenames with spaces, which leads to Gradle's output being
    #     interpreted with a double-quote instead of a single-quote.
    #
    #     # Windows: CMD.EXE
    #     echo 'single "quote"' | CMD.EXE /c echo
    #     single "quote"
    #
    #     # UNIX: MSYS
    #     echo 'single "quote"' | MSYS echo
    #     "single "quote""
    #
    # The output for both is the identical standard input stdout... which is used by
    # terminal commands and JUnit-compatible test process.  Very useful for debugging.
    #
    # For more info, see:
    # http://www.faqs.org/qaPages (general FAQ for zsh).
    #   + https://unix.stackexchange.com/questions/147537/array-in-bash-sh
    #   + https://unix.stackexchange.com/questions/282878/ear

    # Array the arguments in the same way that Launch4j does when creating the JVM for
    # the Launch4j-generated executable in jar.  See:
    #   + http://docs.oracle.com/javase/7/docs/technotes/guides/lang/environment.html
    #   + http://<a href="http://docs.oracle.com/javase/7/docs/technotes/guides/lang/environment.html
    #   + http://<blockquote>Hey guys
    #   + http://<a href="http://docs.oracle.com/javase/7/docs/technotes/guides/lang/environment.html
    #   + http://<code><blockquote>Hey guys
    #   + http://<code><blockquote>Hey guys

    CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

    # Collect all arguments for the java command, following the shell quoting and substitution rules of Windows for CMD.EXE.
    if ! "$cygwin" && ! "$msys" && ! "$darwin" ; then
        # Escape the arguments because the shell will interpret them
        #   * This is done by escaping and quoting each literal character.
        #   * See below for the original documentation of the
        #   *  /t and /c flags to the batch file.
        #   * The batch file will also *not* be expanded.
        # This is the shell script that sets the classpath and execution.
        # This script is used by Gradle wrapper scripts on *nix platforms.
        # This file was generated by the Gradle wrapper.
        #   + The Gradle wrapper is a substitute for the Gradle launcher.
        #   + To generate a new one, run `gradle wrapper` or edit the
        #   +  distributionUrl in gradle/wrapper/gradle-wrapper.properties.
        #   + Enabled: false
        #   + The Gradle wrapper uses a single classpath path.  The Gradle
        #   + wrapper also includes a URL for the Gradle distribution.
        #   + To prevent version conflicts the Gradle wrapper uses a single
        #   + version of the Gradle distribution.
        #   + To use multiple versions of the Gradle distribution, you can
        #   + use the ` -Dgradle.wrapper.version` system property to specify
        #   + the version of Gradle to use, and optionally provide a JAR
        #   + file that contains the Gradle distribution.
        #   + The Gradle wrapper supports 2 types of proxy servers:
        #   +   * HTTP Proxy: The Gradle wrapper uses an HTTP proxy server to
        #   +   * download the Gradle distribution.  The proxy server can be
        #   +   * either HTTP or HTTPS.
        #   +   * Socks Proxy: The Gradle wrapper uses a socks proxy server to
        #   +   * download the Gradle distribution.  The proxy server can be
        #   +   * either HTTP or HTTPS.
        #   +   * For more information about proxy servers, see the Gradle
        #   +   * wrapper documentation.
        CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

        # For Windows NT shells, startup is slow because the Windows NT shell
        # runs the script in a separate cmd.exe process.  To avoid the overhead
        # of the second copy of cmd.exe, the startup script is not invoked.
        # The wrapper function is invoked directly.
        # As we are calling the wrapper function at this point, we need to
        # ensure that the environment variables are set.
        #   + This is done by the official Gradle wrapper scripts.
        CLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar

        # Execute Gradle.
        exec "$JAVACMD" -classpath "$CLASSPATH" org.gradle.wrapper.GradleWrapperMain "$@"
    fi
done
