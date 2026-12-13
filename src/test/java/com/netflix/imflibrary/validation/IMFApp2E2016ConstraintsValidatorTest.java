package com.netflix.imflibrary.validation;

import com.netflix.imflibrary.IMFErrorLogger;
import com.netflix.imflibrary.IMFErrorLoggerImpl;
import com.netflix.imflibrary.RESTfulInterfaces.IMPValidator;
import com.netflix.imflibrary.st2067_2.IMFCompositionPlaylist;
import org.testng.Assert;
import org.testng.annotations.Test;
import testUtils.TestHelper;

import java.io.IOException;
import java.nio.file.Path;

@Test(groups = "unit")
public class IMFApp2E2016ConstraintsValidatorTest
{

    /**
     * Vertical 1080x1920 image essence signaled with the 4K IMF Single Tile Lossy Profile: within the profile's
     * upper bounds, so it is accepted, but flagged as potentially unsupported by implementations.
     */
    @Test
    public void VerticalHD4KProfileResolutionIsSupported() throws IOException
    {
        IMFErrorLogger logger = validate("TestIMP/Application2E2016/CPL_vertical_HD_IMF_Profile_4k_5cd17f9f-4dfa-47d4-8275-db46079de465.xml");

        Assert.assertTrue(logger.getErrors().stream()
                .noneMatch(e -> e.getErrorDescription().contains("does not support image resolution")));
        Assert.assertTrue(logger.getErrors().stream()
                .anyMatch(e -> e.getErrorDescription().contains("may not be supported")));
    }

    private static IMFErrorLogger validate(String resource) throws IOException
    {
        Path inputFile = TestHelper.findResourceByPath(resource);
        IMFErrorLogger logger = new IMFErrorLoggerImpl();

        IMFCompositionPlaylist imfCompositionPlaylist = new IMFCompositionPlaylist(inputFile);
        logger.addAllErrors(imfCompositionPlaylist.getErrors());
        logger.addAllErrors(IMPValidator.validateComposition(imfCompositionPlaylist, null));

        logger.getErrors().forEach(e -> System.out.println(e.getErrorDescription()));
        return logger;
    }
}
